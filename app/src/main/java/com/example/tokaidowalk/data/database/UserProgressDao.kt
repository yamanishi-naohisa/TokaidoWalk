package com.example.tokaidowalk.data.database

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface UserProgressDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(progress: UserProgress)

    @Update
    suspend fun update(progress: UserProgress)

    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getProgress(): UserProgress?

    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun getProgressLive(): LiveData<UserProgress?>

    @Transaction
    suspend fun updateProgress(
        distance: Double,
        virtualDistance: Double,
        duration: Long,
        stationNumber: Int,
        calories: Int = 0,
        steps: Int = 0
    ) {
        val current = getProgress() ?: UserProgress()
        val updated = current.copy(
            totalDistance = current.totalDistance + distance,
            totalVirtualDistance = current.totalVirtualDistance + virtualDistance,
            totalDuration = current.totalDuration + duration,
            totalSessions = current.totalSessions + 1,
            currentStationNumber = stationNumber,
            lastWalkingDate = System.currentTimeMillis(),
            totalCalories = current.totalCalories + calories,
            totalSteps = current.totalSteps + steps
        )
        insert(updated)
    }
}