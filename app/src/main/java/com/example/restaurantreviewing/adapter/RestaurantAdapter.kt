package com.example.restaurantreviewing.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.restaurantreviewing.R
import com.example.restaurantreviewing.model.Restaurant
import java.util.Locale

class RestaurantAdapter(
    private val restaurants: List<Restaurant>,
    private val onClick: (Restaurant) -> Unit,
    private val onFavClick: (Restaurant) -> Unit
) : RecyclerView.Adapter<RestaurantAdapter.RestaurantViewHolder>() {

    class RestaurantViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tv_restaurant_name)
        val location: TextView = view.findViewById(R.id.tv_restaurant_location)
        val rating: TextView = view.findViewById(R.id.tv_restaurant_rating)
        val image: ImageView = view.findViewById(R.id.iv_restaurant_image)
        val btnFavorite: ImageButton = view.findViewById(R.id.btn_favorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RestaurantViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_restaurant_card, parent, false)
        return RestaurantViewHolder(view)
    }

    // This annotation removes the red line from getIdentifier
    @SuppressLint("DiscouragedApi")
    override fun onBindViewHolder(holder: RestaurantViewHolder, position: Int) {
        val res = restaurants[position]
        val context = holder.itemView.context

        holder.name.text = res.name
        holder.location.text = res.location

        // Fixed concatenation warning
        holder.rating.text = String.format(Locale.getDefault(), "⭐ %.1f", res.rating)

        // Set initial favorite icon
        val favIcon = if (res.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
        holder.btnFavorite.setImageResource(favIcon)

        // Loading from drawable-nodpi
        val imageId = context.resources.getIdentifier(res.imageResName, "drawable", context.packageName)

        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(R.drawable.ic_launcher_background)
        }

        holder.itemView.setOnClickListener { onClick(res) }

        holder.btnFavorite.setOnClickListener {
            // 1. Toggle local state
            res.isFavorite = !res.isFavorite

            // 2. Update ONLY the icon (Prevents "Invalidating All Data" warning)
            val newIcon = if (res.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
            holder.btnFavorite.setImageResource(newIcon)

            // 3. Notify external listener (Firebase/ViewModel)
            onFavClick(res)
        }
    }

    override fun getItemCount() = restaurants.size
}