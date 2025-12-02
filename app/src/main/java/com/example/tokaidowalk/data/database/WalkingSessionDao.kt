package com.example.tokaidowalk.data.database

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface WalkingSessionDao {

    @Insert
    suspend fun insert(session: WalkingSession): Long

    @Update
    suspend fun update(session: WalkingSession)

    @Delete
    suspend fun delete(session: WalkingSession)

    @Query("SELECT * FROM walking_sessions ORDER BY startTime DESC")
    fun getAllSessions(): LiveData<List<WalkingSession>>

    @Query("SELECT * FROM walking_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): WalkingSession?

    @Query("SELECT * FROM walking_sessions ORDER BY startTime DESC LIMIT 1")
    suspend fun getLatestSession(): WalkingSession?

    @Query("SELECT COUNT(*) FROM walking_sessions")
    suspend fun getSessionCount(): Int

    @Query("SELECT SUM(totalDistance) FROM walking_sessions")
    suspend fun getTotalDistance(): Double?
}