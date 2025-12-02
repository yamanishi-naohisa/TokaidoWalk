package com.example.tokaidowalk.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "station_achievements",
    foreignKeys = [
        ForeignKey(
            entity = WalkingSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("stationNumber")]
)
data class StationAchievement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessionId: Long,
    val stationNumber: Int,
    val stationName: String,
    val achievedTime: Long,
    val realLatitude: Double,
    val realLongitude: Double,
    val isFirstTime: Boolean = true
)