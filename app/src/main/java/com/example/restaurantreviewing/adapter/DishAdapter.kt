package com.example.restaurantreviewing.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.restaurantreviewing.R
import com.example.restaurantreviewing.model.Dish
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class DishAdapter(
    private val dishes: List<Dish>,
    private val onDishClick: (Dish) -> Unit
) : RecyclerView.Adapter<DishAdapter.MenuViewHolder>() {

    class MenuViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tv_menu_dish_name)
        val desc: TextView = view.findViewById(R.id.tv_menu_dish_desc)
        val price: TextView = view.findViewById(R.id.tv_menu_dish_price)
        val image: ImageView = view.findViewById(R.id.iv_menu_dish_image)
        // btnFavDish removed to prevent null pointer crash
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dish_menu, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val dish = dishes[position]

        // 1. Format Name and Description
        holder.name.text = dish.name ?: "Unknown Dish"
        holder.desc.text = dish.getShortDescription()

        // 2. Format Price (e.g., 45.000 VND)
        holder.price.text = formatPrice(dish.price ?: 0L)

        // 3. Handle Image Loading
        val context = holder.itemView.context
        val imgName = if (dish.imageResName.isNullOrEmpty()) "ic_launcher_background" else dish.imageResName
        val imageId = context.resources.getIdentifier(imgName, "drawable", context.packageName)

        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(R.drawable.ic_launcher_background)
        }

        // 4. Item Click logic
        holder.itemView.setOnClickListener { onDishClick(dish) }
    }

    private fun formatPrice(price: Long): String {
        val symbols = DecimalFormatSymbols(Locale.US)
        symbols.groupingSeparator = '.'
        val formatter = DecimalFormat("#,###", symbols)
        return "${formatter.format(price)} VND"
    }

    override fun getItemCount() = dishes.size
}