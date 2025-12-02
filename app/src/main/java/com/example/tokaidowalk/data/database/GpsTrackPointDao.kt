package com.example.tokaidowalk.data.database

import androidx.room.*

@Dao
interface GpsTrackPointDao {

    @Insert
    suspend fun insert(point: GpsTrackPoint): Long

    @Insert
    suspend fun insertAll(points: List<GpsTrackPoint>)

    @Query("SELECT * FROM gps_track_points WHERE sessionId = :sessionId ORDER BY timestamp")
    suspend fun getTrackPointsBySession(sessionId: Long): List<GpsTrackPoint>

    @Query("DELETE FROM gps_track_points WHERE sessionId = :sessionId")
    suspend fun deleteBySession(sessionId: Long)

    @Query("SELECT COUNT(*) FROM gps_track_points WHERE sessionId = :sessionId")
    suspend fun getPointCount(sessionId: Long): Int
}