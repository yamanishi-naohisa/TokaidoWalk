package com.example.tokaidowalk.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey
    val id: Int = 1,
    val totalDistance: Double = 0.0,
    val totalVirtualDistance: Double = 0.0,
    val totalDuration: Long = 0,
    val totalSessions: Int = 0,
    val currentStationNumber: Int = 0,
    val lastWalkingDate: Long = 0,
    val totalCalories: Int = 0,
    val totalSteps: Int = 0
)