package com.example.restaurantreviewing.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Dish(
    val id: String = "",
    val restaurantId: String = "",
    val name: String = "",
    val description: String = "",
    val price: Long = 0,
    val rating: Double = 0.0,
    val imageResName: String = "ic_launcher_background",
    val isFavorite: Boolean = false
) {
    // Helper function to handle your "30 character limit" requirement for the list view
    fun getShortDescription(): String {
        return if (description.length > 30) {
            description.take(30) + "..."
        } else {
            description
        }
    }
}