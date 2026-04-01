package com.example.restaurantreviewing.model

data class Booking(
    var id: String = "",
    val restaurantId: String = "",
    val restaurantName: String = "",
    val date: String = "",
    val time: String = "",
    val guests: Int = 1,
    val userEmail: String = ""
)