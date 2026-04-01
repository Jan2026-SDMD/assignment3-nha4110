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
    private val onDishClick: (Dish) -> Unit
) : RecyclerView.Adapter<DishAdapter.MenuViewHolder>() {

    class MenuViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tv_menu_dish_name)
        val desc: TextView = view.findViewById(R.id.tv_menu_dish_desc)
        val price: TextView = view.findViewById(R.id.tv_menu_dish_price)
        val image: ImageView = view.findViewById(R.id.iv_menu_dish_image)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dish_menu, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val dish = dishes[position]

        holder.name.text = dish.name ?: "Unknown Dish"
        holder.price.text = "${dish.price ?: 0} VND"
        holder.desc.text = dish.getShortDescription()

        val context = holder.itemView.context
        val imgName = if (dish.imageResName.isNullOrEmpty()) "ic_launcher_background" else dish.imageResName
        val imageId = context.resources.getIdentifier(imgName, "drawable", context.packageName)

        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(R.drawable.ic_launcher_background)
        }

        holder.itemView.setOnClickListener { onDishClick(dish) }
    }

    override fun getItemCount() = dishes.size
}