package com.example.restaurantreviewing.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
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
        binding.rvDishes.layoutManager = LinearLayoutManager(requireContext())

        // Get the ID passed from HomeFragment
        val restaurantId = arguments?.getString("restaurantId") ?: "res01"

        loadRestaurantData(restaurantId)
        loadDishes(restaurantId)
    }

    private fun loadRestaurantData(id: String) {
        val ref = FirebaseDatabase.getInstance(dbUrl).getReference("restaurants").child(id)
        ref.addValueEventListener(object : ValueEventListener {
            @SuppressLint("DiscouragedApi")
            override fun onDataChange(snapshot: DataSnapshot) {
                val restaurant = snapshot.getValue(Restaurant::class.java)
                restaurant?.let {
                    binding.tvName.text = it.name
                    binding.tvLocationInfo.text = it.location
                    binding.tvRating.text = "⭐ ${it.rating}"
                    binding.tvReviews.text = "(${it.reviewCount} reviews)"

                    val imageId = resources.getIdentifier(it.imageResName, "drawable", requireContext().packageName)
                    if (imageId != 0) binding.restaurantBanner.setImageResource(imageId)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun loadDishes(restaurantId: String) {
        // Pointing to the new nested structure: dishes -> res01
        val ref = FirebaseDatabase.getInstance(dbUrl)
            .getReference("dishes")
            .child(restaurantId)

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val dishList = mutableListOf<Dish>()
                if (snapshot.exists()) {
                    for (child in snapshot.children) {
                        val dish = child.getValue(Dish::class.java)
                        if (dish != null) {
                            dishList.add(dish)
                        }
                    }
                }
                binding.rvDishes.adapter = DishAdapter(dishList) { _ -> }
            }
            override fun onCancelled(error: DatabaseError) {
                android.util.Log.e("FirebaseError", error.message)
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}