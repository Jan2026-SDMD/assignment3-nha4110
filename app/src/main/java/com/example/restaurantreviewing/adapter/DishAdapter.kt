package com.example.restaurantreviewing.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.restaurantreviewing.R
import com.example.restaurantreviewing.model.Dish

class DishAdapter(
    private val dishes: List<Dish>,
    private val onDishClick: (Dish) -> Unit // Click listener for the Detail View
) : RecyclerView.Adapter<DishAdapter.DishViewHolder>() {

    class DishViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tv_menu_dish_name)
        val desc: TextView = view.findViewById(R.id.tv_menu_dish_desc)
        val price: TextView = view.findViewById(R.id.tv_menu_dish_price)
        val image: ImageView = view.findViewById(R.id.iv_menu_dish_image)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DishViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dish_menu, parent, false)
        return DishViewHolder(view)
    }

    override fun onBindViewHolder(holder: DishViewHolder, position: Int) {
        val dish = dishes[position]

        holder.name.text = dish.name
        // Use your helper function for the 30-char limit
        holder.desc.text = dish.getShortDescription()
        holder.price.text = "${dish.price} VND"

        // Load image from resources
        val context = holder.itemView.context
        val imageId = context.resources.getIdentifier(dish.imageResName, "drawable", context.packageName)
        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        }

        holder.itemView.setOnClickListener { onDishClick(dish) }
    }

    override fun getItemCount() = dishes.size
}