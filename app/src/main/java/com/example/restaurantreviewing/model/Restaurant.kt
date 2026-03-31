package com.example.restaurantreviewing.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Restaurant(
    val id: String = "",
    val name: String = "",
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val location: String = "",
    val isChain: Boolean = false,
    val imageResName: String = "ic_launcher_background" // matches drawable filename
)