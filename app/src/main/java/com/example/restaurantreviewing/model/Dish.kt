package com.example.restaurantreviewing.model

import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.PropertyName

@IgnoreExtraProperties
data class Dish(
    @get:PropertyName("id") @set:PropertyName("id") var id: String? = "",
    @get:PropertyName("name") @set:PropertyName("name") var name: String? = "",
    @get:PropertyName("description") @set:PropertyName("description") var description: String? = "",
    @get:PropertyName("price") @set:PropertyName("price") var price: Long? = 0L,
    @get:PropertyName("rating") @set:PropertyName("rating") var rating: Any? = null,
    @get:PropertyName("imageResName") @set:PropertyName("imageResName") var imageResName: String? = ""
) {
    fun getShortDescription(): String {
        val desc = description ?: ""
        return if (desc.length > 30) desc.take(30) + "..." else desc
    }
}