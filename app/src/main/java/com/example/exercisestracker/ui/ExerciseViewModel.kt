package com.example.exercisestracker.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.exercisestracker.data.Exercise
import com.example.exercisestracker.data.ExerciseDatabase
import com.example.exercisestracker.repository.ExerciseRepository
import kotlinx.coroutines.launch

class ExerciseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExerciseRepository
    val allExercises: LiveData<List<Exercise>>
    val daysCount: LiveData<Int>

    init {
        val exerciseDao = ExerciseDatabase.getDatabase(application).exerciseDao()
        repository = ExerciseRepository(exerciseDao)
        allExercises = repository.allExercises
        daysCount = repository.daysCount
    }

    fun insert(exercise: Exercise) = viewModelScope.launch {
        repository.insert(exercise)
    }

    fun update(exercise: Exercise) = viewModelScope.launch {
        repository.update(exercise)
    }

    fun delete(exercise: Exercise) = viewModelScope.launch {
        repository.delete(exercise)
    }
}
