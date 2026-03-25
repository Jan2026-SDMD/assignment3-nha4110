package com.example.exercisestracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val reps: Int,
    val weight: Double,
    val genderType: String,
    val timestamp: Long = System.currentTimeMillis()
)
