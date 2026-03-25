package com.example.exercisestracker.repository

import androidx.lifecycle.LiveData
import com.example.exercisestracker.data.Exercise
import com.example.exercisestracker.data.ExerciseDao

class ExerciseRepository(private val exerciseDao: ExerciseDao) {

    val allExercises: LiveData<List<Exercise>> = exerciseDao.getAllExercises()
    val daysCount: LiveData<Int> = exerciseDao.getDaysCount()

    suspend fun insert(exercise: Exercise) {
        exerciseDao.insert(exercise)
    }

    suspend fun update(exercise: Exercise) {
        exerciseDao.update(exercise)
    }

    suspend fun delete(exercise: Exercise) {
        exerciseDao.delete(exercise)
    }
}
