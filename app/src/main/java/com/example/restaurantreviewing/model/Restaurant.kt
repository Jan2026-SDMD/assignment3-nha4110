package com.example.restaurantreviewing.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Restaurant(
    var id: String = "",
    var name: String = "",
    var location: String = "",
    var rating: Double = 0.0,
    var reviewCount: Int = 0,
    var imageResName: String = "",
    var isChain: Boolean = false,
    var isFavorite: Boolean = false // Ensure this matches the error
)