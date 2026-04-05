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
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_restaurant_card, parent, false)
        return RestaurantViewHolder(view)
    }

    @SuppressLint("DiscouragedApi")
    override fun onBindViewHolder(holder: RestaurantViewHolder, position: Int) {
        val res = restaurants[position]
        val context = holder.itemView.context

        // 1. Set Basic Text (No '?:' used here to avoid the "Reduced Call" warning)
        holder.name.text = res.name
        holder.location.text = res.location

        // 2. Format Rating String
        holder.rating.text = String.format(Locale.getDefault(), "⭐ %.1f", res.rating)

        // 3. Handle Favorite Icon State
        val favIcon = if (res.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
        holder.btnFavorite.setImageResource(favIcon)

        // 4. Handle Dynamic Image Loading (ANTI-FLICKER FIX)
        val imgName = res.imageResName

        // We check if imgName is null or empty before looking up the ID
        val imageId = if (imgName.isNotEmpty()) {
            context.resources.getIdentifier(imgName, "drawable", context.packageName)
        } else 0

        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            // FIX: Use transparent instead of ic_launcher_background to stop the green flicker
            holder.image.setImageResource(android.R.color.transparent)
        }

        // 5. Click Listeners
        holder.itemView.setOnClickListener {
            onClick(res)
        }

        holder.btnFavorite.setOnClickListener {
            res.isFavorite = !res.isFavorite
            onFavClick(res)
            // Refresh only this item to update the heart icon
            notifyItemChanged(position)
        }
    }

    override fun getItemCount() = restaurants.size
}