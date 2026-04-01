package com.example.restaurantreviewing.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.restaurantreviewing.R
import com.example.restaurantreviewing.adapter.DishAdapter
import com.example.restaurantreviewing.databinding.FragmentRestaurantDetailBinding
import com.example.restaurantreviewing.model.Dish
import com.example.restaurantreviewing.model.Restaurant
import com.google.firebase.database.*

class RestaurantDetailFragment : Fragment() {

    private var _binding: FragmentRestaurantDetailBinding? = null
    private val binding get() = _binding!!
    private val dbUrl = "https://restaurant-review-b4a73-default-rtdb.asia-southeast1.firebasedatabase.app"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRestaurantDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val restaurantId = arguments?.getString("restaurantId") ?: return

        // 1. Back Button Logic
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // 2. Navigation to Booking Page (Passes Data to Page 4)
        binding.btnBooking.setOnClickListener {
            val bundle = Bundle().apply {
                putString("restaurantId", restaurantId)
                putString("restaurantName", binding.tvName.text.toString())
            }
            findNavController().navigate(R.id.action_restaurantDetailFragment_to_bookingFragment, bundle)
        }

        // 3. Setup RecyclerView for Dishes
        binding.rvDishes.layoutManager = LinearLayoutManager(requireContext())

        // 4. Load Data from Firebase
        loadRestaurantData(restaurantId)
        loadDishes(restaurantId)
    }

    private fun loadRestaurantData(id: String) {
        val ref = FirebaseDatabase.getInstance(dbUrl).getReference("restaurants").child(id)
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val restaurant = snapshot.getValue(Restaurant::class.java)
                restaurant?.let {
                    binding.tvName.text = it.name
                    binding.tvLocationInfo.text = it.location
                    binding.tvRating.text = "⭐ ${it.rating}"
                    binding.tvReviews.text = "(${it.reviewCount} reviews)"

                    // Dynamic image loading from Drawables
                    val context = requireContext()
                    val imageId = context.resources.getIdentifier(
                        it.imageResName, "drawable", context.packageName
                    )

                    if (imageId != 0) {
                        binding.restaurantBanner.setImageResource(imageId)
                    } else {
                        binding.restaurantBanner.setImageResource(R.drawable.ic_launcher_background)
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun loadDishes(restaurantId: String) {
        val ref = FirebaseDatabase.getInstance(dbUrl).getReference("dishes").child(restaurantId)
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val dishList = mutableListOf<Dish>()
                snapshot.children.forEach { child ->
                    child.getValue(Dish::class.java)?.let { dish ->
                        dishList.add(dish)
                    }
                }
                // Update the Adapter with formatted price logic
                binding.rvDishes.adapter = DishAdapter(dishList) { /* Optional: handle dish clicks */ }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}