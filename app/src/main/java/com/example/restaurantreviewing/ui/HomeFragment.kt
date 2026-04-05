package com.example.restaurantreviewing.ui

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.restaurantreviewing.R
import com.example.restaurantreviewing.adapter.RestaurantAdapter
import com.example.restaurantreviewing.databinding.FragmentHomeBinding
import com.example.restaurantreviewing.model.Restaurant
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.*
import java.text.Normalizer
import java.util.regex.Pattern

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val debugTag = "HomeFragmentDebug"
    private val dbUrl = "https://restaurant-review-b4a73-default-rtdb.asia-southeast1.firebasedatabase.app"

    private var allRestaurants = mutableListOf<Restaurant>()
    private var displayList = mutableListOf<Restaurant>()
    private var favoriteIds = mutableSetOf<String>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        loadRestaurants()
        setupUserHeader()
        binding.btnFilter.setOnClickListener { showSortDialog() }
    }

    private fun setupRecyclerView() {
        binding.rvRestaurants.layoutManager = LinearLayoutManager(requireContext())
        // Initialize adapter with the current displayList
        val adapter = RestaurantAdapter(displayList, { restaurant ->
            val bundle = Bundle().apply { putString("restaurantId", restaurant.id) }
            findNavController().navigate(R.id.action_homeFragment_to_restaurantDetailFragment, bundle)
        }, { favRestaurant ->
            handleFavoriteClick(favRestaurant)
        })
        binding.rvRestaurants.adapter = adapter
    }

    private fun loadRestaurants() {
        if (!isAdded) return
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val email = sharedPref.getString("userEmail", "") ?: ""

        if (email.isEmpty()) {
            fetchRestaurantData(emptySet())
            return
        }

        val userId = email.replace(".", "_").replace("@", "_")
        val favRef = FirebaseDatabase.getInstance(dbUrl).getReference("users").child(userId).child("favorites")

        favRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(favSnapshot: DataSnapshot) {
                if (!isAdded || _binding == null) return
                favoriteIds.clear()
                for (child in favSnapshot.children) {
                    child.key?.let { favoriteIds.add(it) }
                }
                fetchRestaurantData(favoriteIds)
            }
            override fun onCancelled(error: DatabaseError) { Log.e(debugTag, error.message) }
        })
    }

    private fun fetchRestaurantData(favIds: Set<String>) {
        FirebaseDatabase.getInstance(dbUrl).getReference("restaurants")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!isAdded || _binding == null) return

                    val newList = mutableListOf<Restaurant>()
                    for (child in snapshot.children) {
                        child.getValue(Restaurant::class.java)?.let { restaurant ->
                            restaurant.id = child.key ?: ""
                            restaurant.isFavorite = favIds.contains(restaurant.id)
                            newList.add(restaurant)
                        }
                    }
                    allRestaurants.clear()
                    allRestaurants.addAll(newList)
                    filterAndDisplay()
                }
                override fun onCancelled(error: DatabaseError) { Log.e(debugTag, error.message) }
            })
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                binding.searchView.clearFocus()
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                filterAndDisplay(newText)
                return true
            }
        })
    }

    /**
     * Optimized List Updates using DiffUtil
     * This replaces notifyDataSetChanged() with specific change events
     */
    private fun filterAndDisplay(query: String? = binding.searchView.query.toString()) {
        if (_binding == null) return
        val cleanQuery = query?.trim() ?: ""

        val filtered = if (cleanQuery.isEmpty()) {
            allRestaurants.toList()
        } else {
            allRestaurants.filter { restaurant ->
                val normalizedName = removeAccents(restaurant.name)
                val normalizedQuery = removeAccents(cleanQuery)
                normalizedName.contains(normalizedQuery, ignoreCase = true) ||
                        restaurant.location.contains(cleanQuery, ignoreCase = true)
            }
        }

        updateListWithDiff(filtered)
    }

    private fun updateListWithDiff(newList: List<Restaurant>) {
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize(): Int = displayList.size
            override fun getNewListSize(): Int = newList.size

            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return displayList[oldItemPosition].id == newList[newItemPosition].id
            }

            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                val oldItem = displayList[oldItemPosition]
                val newItem = newList[newItemPosition]
                return oldItem.name == newItem.name &&
                        oldItem.isFavorite == newItem.isFavorite &&
                        oldItem.rating == newItem.rating
            }
        }

        val diffResult = DiffUtil.calculateDiff(diffCallback)

        displayList.clear()
        displayList.addAll(newList)
        diffResult.dispatchUpdatesTo(binding.rvRestaurants.adapter!!)
    }

    private fun removeAccents(s: String?): String {
        if (s == null) return ""
        val temp = Normalizer.normalize(s, Normalizer.Form.NFD)
        return Pattern.compile("\\p{InCombiningDiacriticalMarks}+").matcher(temp).replaceAll("").lowercase()
    }

    private fun showSortDialog() {
        val options = arrayOf("Rating (High to Low)", "Rating (Low to High)", "Name (A-Z)", "Name (Z-A)")

        AlertDialog.Builder(requireContext())
            .setTitle("Sort Restaurants")
            .setItems(options) { _, which ->
                val sortedList = when (which) {
                    0 -> displayList.sortedByDescending { it.rating }
                    1 -> displayList.sortedBy { it.rating }
                    2 -> displayList.sortedBy { it.name }
                    3 -> displayList.sortedByDescending { it.name }
                    else -> displayList
                }
                updateListWithDiff(sortedList)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun handleFavoriteClick(restaurant: Restaurant) {
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val email = sharedPref.getString("userEmail", null)

        if (email == null) {
            Snackbar.make(binding.root, "Please login to favorite", Snackbar.LENGTH_LONG)
                .setAction("Login") { navigateToProfile() }.show()

            // Revert the local state since update failed
            restaurant.isFavorite = false
            updateListWithDiff(displayList.toList())
            return
        }

        val userId = email.replace(".", "_").replace("@", "_")
        val userFavRef = FirebaseDatabase.getInstance(dbUrl).getReference("users")
            .child(userId).child("favorites").child(restaurant.id)

        if (restaurant.isFavorite) {
            userFavRef.setValue(true)
        } else {
            userFavRef.setValue(null)
        }
        // Note: loadRestaurants() addValueEventListener will trigger automatically
        // to update the UI via fetchRestaurantData -> filterAndDisplay
    }

    private fun setupUserHeader() {
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPref.getString("userName", null) != null
        binding.btnSignupNav.visibility = if (isLoggedIn) View.GONE else View.VISIBLE
        binding.ivUserProfile.visibility = if (isLoggedIn) View.VISIBLE else View.GONE

        val clickListener = View.OnClickListener { navigateToProfile() }
        binding.ivUserProfile.setOnClickListener(clickListener)
        binding.btnSignupNav.setOnClickListener(clickListener)
    }

    private fun navigateToProfile() {
        if (isAdded) {
            findNavController().navigate(R.id.action_homeFragment_to_profileFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}