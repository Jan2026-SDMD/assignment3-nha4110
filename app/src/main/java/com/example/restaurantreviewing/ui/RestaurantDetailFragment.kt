package com.example.restaurantreviewing.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.restaurantreviewing.adapter.DishAdapter
import com.example.restaurantreviewing.databinding.FragmentRestaurantDetailBinding
import com.example.restaurantreviewing.model.Dish
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class RestaurantDetailFragment : Fragment() {

    private var _binding: FragmentRestaurantDetailBinding? = null
    private val binding get() = _binding!!

    // Use your specific Singapore RTDB URL
    private val dbUrl = "https://restaurant-review-b4a73-default-rtdb.asia-southeast1.firebasedatabase.app"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRestaurantDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize RecyclerView with empty list to avoid crashes
        binding.rvDishes.layoutManager = LinearLayoutManager(requireContext())

        val restaurantId = "res01"
        loadDishes(restaurantId)
    }

    private fun loadDishes(id: String) {
        // We look in top-level "dishes" and filter by "restaurantId"
        val ref = FirebaseDatabase.getInstance(dbUrl).getReference("dishes")
        val query = ref.orderByChild("restaurantId").equalTo(id)

        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val dishList = mutableListOf<Dish>()
                if (snapshot.exists()) {
                    for (child in snapshot.children) {
                        val dish = child.getValue(Dish::class.java)
                        dish?.let { dishList.add(it) }
                    }
                }

                // Set the adapter with the click listener
                binding.rvDishes.adapter = DishAdapter(dishList) { selectedDish ->
                    // Here you would navigate to the full Dish Detail View
                    // findNavController().navigate(...)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Connection failed
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}