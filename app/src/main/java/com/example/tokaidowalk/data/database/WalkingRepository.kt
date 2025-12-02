package com.example.tokaidowalk.data.database

class WalkingRepository(private val database: AppDatabase) {

    private val sessionDao = database.walkingSessionDao()
    private val trackPointDao = database.gpsTrackPointDao()
    private val achievementDao = database.stationAchievementDao()
    private val progressDao = database.userProgressDao()

    // セッション関連
    suspend fun insertSession(session: WalkingSession): Long {
        return sessionDao.insert(session)
    }

    suspend fun updateSession(session: WalkingSession) {
        sessionDao.update(session)
    }

    fun getAllSessions() = sessionDao.getAllSessions()

    suspend fun getSessionById(id: Long) = sessionDao.getSessionById(id)

    // トラックポイント関連
    suspend fun insertTrackPoint(point: GpsTrackPoint): Long {
        return trackPointDao.insert(point)
    }

    suspend fun getTrackPoints(sessionId: Long) = trackPointDao.getTrackPointsBySession(sessionId)

    // 宿場到達関連
    suspend fun insertAchievement(achievement: StationAchievement): Long {
        return achievementDao.insert(achievement)
    }

    suspend fun getAchievedStations() = achievementDao.getAchievedStations()

    fun getAllAchievements() = achievementDao.getAllAchievements()

    // 進捗関連
    suspend fun getProgress() = progressDao.getProgress()

    fun getProgressLive() = progressDao.getProgressLive()

    suspend fun updateProgress(
        distance: Double,
        virtualDistance: Double,
        duration: Long,
        stationNumber: Int,
        calories: Int = 0,
        steps: Int = 0
    ) {
        progressDao.updateProgress(distance, virtualDistance, duration, stationNumber, calories, steps)
    }
}