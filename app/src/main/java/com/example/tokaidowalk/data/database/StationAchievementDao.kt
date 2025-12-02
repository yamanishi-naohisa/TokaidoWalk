package com.example.tokaidowalk.data.database

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface StationAchievementDao {

    @Insert
    suspend fun insert(achievement: StationAchievement): Long

    @Query("SELECT * FROM station_achievements WHERE sessionId = :sessionId ORDER BY achievedTime")
    suspend fun getAchievementsBySession(sessionId: Long): List<StationAchievement>

    @Query("SELECT * FROM station_achievements ORDER BY achievedTime DESC")
    fun getAllAchievements(): LiveData<List<StationAchievement>>

    @Query("SELECT DISTINCT stationNumber FROM station_achievements ORDER BY stationNumber")
    suspend fun getAchievedStations(): List<Int>

    @Query("SELECT COUNT(DISTINCT stationNumber) FROM station_achievements")
    suspend fun getAchievedStationCount(): Int

    @Query("SELECT * FROM station_achievements WHERE stationNumber = :stationNumber LIMIT 1")
    suspend fun getFirstAchievement(stationNumber: Int): StationAchievement?
}