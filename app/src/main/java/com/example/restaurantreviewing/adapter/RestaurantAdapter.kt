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

    @SuppressLint("DiscouragedApi")
    override fun onBindViewHolder(holder: RestaurantViewHolder, position: Int) {
        val res = restaurants[position]
        holder.name.text = res.name
        holder.location.text = res.location

        // FIX: "Do not concatenate" warning
        // Best practice: Use String.format or string resources for localization
        holder.rating.text = String.format(Locale.getDefault(), "⭐ %.1f", res.rating)

        // Ensure these IDs match your res/drawable filenames exactly
        val favIcon = if (res.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
        holder.btnFavorite.setImageResource(favIcon)

        val context = holder.itemView.context
        val imageId = context.resources.getIdentifier(res.imageResName, "drawable", context.packageName)

        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(R.drawable.ic_launcher_background)
        }

        holder.itemView.setOnClickListener { onClick(res) }

        holder.btnFavorite.setOnClickListener {
            // Toggle local state immediately for better UX
            res.isFavorite = !res.isFavorite
            onFavClick(res)
            notifyItemChanged(position)
        }
    }

    override fun getItemCount() = restaurants.size
}