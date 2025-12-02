package com.example.tokaidowalk.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "walking_sessions")
data class WalkingSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startTime: Long,
    val endTime: Long,
    val totalDistance: Double,
    val totalDuration: Long,
    val virtualDistance: Double,
    val startStationNumber: Int,
    val endStationNumber: Int,
    val startLatitude: Double,
    val startLongitude: Double,
    val endLatitude: Double,
    val endLongitude: Double,
    val averageSpeed: Double,
    val calories: Int = 0,
    val steps: Int = 0
)