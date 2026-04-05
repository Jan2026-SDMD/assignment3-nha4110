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

        // 1. Text Data binding
        holder.name.text = dish.name ?: context.getString(R.string.app_name)
        holder.desc.text = dish.getShortDescription()
        holder.price.text = formatPrice(dish.price ?: 0L)

        // 2. Dynamic Image Loading
        // Use ?: "" to convert String? to String. This prevents the "nullable receiver" error.
        val imgName = dish.imageResName ?: ""

        // Now imgName is guaranteed not to be null, so .isNotEmpty() is allowed.
        val imageId = if (imgName.isNotEmpty()) {
            context.resources.getIdentifier(imgName, "drawable", context.packageName)
        } else 0

        // 3. Image Logic with specific fallback
        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(R.drawable.dish_image)
        }

        holder.itemView.setOnClickListener { onDishClick(dish) }
    }

    /**
     * Formats price with dot separators (e.g., 50.000 VND)
     */
    private fun formatPrice(price: Long): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = '.'
        }
        val formatter = DecimalFormat("#,###", symbols)
        return "${formatter.format(price)} VND"
    }

    override fun getItemCount() = dishes.size
}