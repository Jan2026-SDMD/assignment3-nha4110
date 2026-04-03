package com.example.restaurantreviewing.adapter

import android.annotation.SuppressLint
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
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dish_menu, parent, false)
        return MenuViewHolder(view)
    }

    @SuppressLint("DiscouragedApi")
    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val dish = dishes[position]
        val context = holder.itemView.context

        // 1. Text Data
        holder.name.text = dish.name ?: "Unknown Dish"
        holder.desc.text = dish.getShortDescription()
        holder.price.text = formatPrice(dish.price ?: 0L)

        // 2. Dynamic Image Loading with Fallback to dish_image.png
        val imgName = dish.imageResName

        // Try to find the specific dish image first
        var imageId = if (!imgName.isNullOrEmpty()) {
            context.resources.getIdentifier(imgName, "drawable", context.packageName)
        } else 0

        // If specific image is missing (0), use the default dish_image
        if (imageId == 0) {
            imageId = R.drawable.dish_image
        }

        // Final safety check: if dish_image is also missing, use launcher background
        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(R.drawable.ic_launcher_background)
        }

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