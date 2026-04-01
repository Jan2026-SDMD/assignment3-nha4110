package com.example.restaurantreviewing.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.restaurantreviewing.R
import com.example.restaurantreviewing.adapter.RestaurantAdapter
import com.example.restaurantreviewing.databinding.FragmentHomeBinding
import com.example.restaurantreviewing.model.Restaurant
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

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
        val adapter = RestaurantAdapter(displayList, { restaurant ->
            val bundle = Bundle().apply { putString("restaurantId", restaurant.id) }
            findNavController().navigate(R.id.action_homeFragment_to_restaurantDetailFragment, bundle)
        }, { favRestaurant ->
            handleFavoriteClick(favRestaurant)
        })
        binding.rvRestaurants.adapter = adapter
    }

    private fun loadRestaurants() {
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
                favoriteIds.clear()
                for (child in favSnapshot.children) {
                    child.key?.let { favoriteIds.add(it) }
                }
                fetchRestaurantData(favoriteIds)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun fetchRestaurantData(favIds: Set<String>) {
        FirebaseDatabase.getInstance(dbUrl).getReference("restaurants")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    allRestaurants.clear()
                    for (child in snapshot.children) {
                        child.getValue(Restaurant::class.java)?.let { restaurant ->
                            restaurant.id = child.key ?: ""
                            restaurant.isFavorite = favIds.contains(restaurant.id)
                            allRestaurants.add(restaurant)
                        }
                    }
                    filterAndDisplay()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                filterAndDisplay(newText)
                return true
            }
        })
    }

    private fun filterAndDisplay(query: String? = binding.searchView.query.toString()) {
        val filtered = if (query.isNullOrEmpty()) {
            allRestaurants
        } else {
            allRestaurants.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.location.contains(query, ignoreCase = true)
            }
        }

        displayList.clear()
        displayList.addAll(filtered)
        binding.rvRestaurants.adapter?.notifyDataSetChanged()
    }

    private fun showSortDialog() {
        val options = arrayOf(
            "Rating (High to Low)",
            "Rating (Low to High)",
            "Name (A-Z)",
            "Name (Z-A)"
        )
        AlertDialog.Builder(requireContext())
            .setTitle("Sort Restaurants")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> displayList.sortByDescending { it.rating }
                    1 -> displayList.sortBy { it.rating }
                    2 -> displayList.sortBy { it.name }
                    3 -> displayList.sortByDescending { it.name }
                }
                binding.rvRestaurants.adapter?.notifyDataSetChanged()
            }
            .show()
    }

    private fun handleFavoriteClick(restaurant: Restaurant) {
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val email = sharedPref.getString("userEmail", null)

        if (email == null) {
            Snackbar.make(binding.root, "Please login to favorite restaurants", Snackbar.LENGTH_LONG)
                .setAction("Login") { navigateToProfile() }
                .show()
            return
        }

        val userId = email.replace(".", "_").replace("@", "_")
        val userFavRef = FirebaseDatabase.getInstance(dbUrl)
            .getReference("users")
            .child(userId)
            .child("favorites")
            .child(restaurant.id)

        if (restaurant.isFavorite) {
            userFavRef.setValue(true)
        } else {
            userFavRef.removeValue()
        }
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
        findNavController().navigate(R.id.action_homeFragment_to_profileFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}