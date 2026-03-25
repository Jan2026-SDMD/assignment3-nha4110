package com.example.exercisestracker.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY timestamp DESC")
    fun getAllExercises(): LiveData<List<Exercise>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exercise: Exercise)

    @Update
    suspend fun update(exercise: Exercise)

    @Delete
    suspend fun delete(exercise: Exercise)

    @Query("SELECT COUNT(DISTINCT(date(timestamp / 1000, 'unixepoch'))) FROM exercises")
    fun getDaysCount(): LiveData<Int>
}
