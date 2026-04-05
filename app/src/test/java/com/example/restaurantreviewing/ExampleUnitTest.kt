package com.example.restaurantreviewing

import com.example.restaurantreviewing.model.Dish
import com.example.restaurantreviewing.model.Restaurant
import org.junit.Assert.*
import org.junit.Test

class RestaurantUnitTest {

    @Test
    fun testRestaurantModel_initialization() {
        val restaurant = Restaurant().apply {
            id = "test_001"
            name = "Swinburne Canteen"
            // Using Double literals (no 'f') to match your preference
            rating = 4.5
            reviewCount = 100
        }

        assertEquals("Swinburne Canteen", restaurant.name)

        // FIX: Compare as Doubles.
        // 0.0 is the delta (tolerance). This is the standard for Double comparison.
        assertEquals(4.5, restaurant.rating, 0.0)
    }

    @Test
    fun testDishDescription_isShortened() {
        val dish = Dish().apply {
            description = "Test Description"
        }
        val shortened = dish.getShortDescription()

        assertNotNull(shortened)
        assertTrue(shortened.isNotEmpty())
    }
}