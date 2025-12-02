package com.example.tokaidowalk.service

import android.content.Context
import com.example.tokaidowalk.data.database.*
import com.example.tokaidowalk.data.models.TokaidoData
import com.example.tokaidowalk.utils.DistanceCalculator
import com.example.tokaidowalk.utils.LocationTracker
import com.example.tokaidowalk.utils.LocationUpdate

class WalkingSessionManager(
    private val context: Context,
    private val repository: WalkingRepository
) {

    private val locationTracker = LocationTracker(context)
    private var currentSessionId: Long? = null
    private var sessionStartTime: Long = 0
    private var startVirtualDistance: Double = 0.0
    private var trackPoints = mutableListOf<GpsTrackPoint>()

    suspend fun startSession(): Boolean {
        if (!locationTracker.hasLocationPermission()) {
            return false
        }

        val progress = repository.getProgress()
        startVirtualDistance = progress?.totalVirtualDistance ?: 0.0

        sessionStartTime = System.currentTimeMillis()
        locationTracker.reset()
        trackPoints.clear()

        return true
    }

    suspend fun processLocationUpdate(update: LocationUpdate) {
        val sessionId = currentSessionId ?: return

        val virtualDistance = startVirtualDistance +
                DistanceCalculator.realToVirtualDistance(update.totalDistance)

        val trackPoint = GpsTrackPoint(
            sessionId = sessionId,
            timestamp = update.timestamp,
            latitude = update.latitude,
            longitude = update.longitude,
            altitude = update.altitude,
            accuracy = update.accuracy,
            speed = update.speed,
            virtualDistance = virtualDistance
        )

        trackPoints.add(trackPoint)

        if (trackPoints.size >= 10) {
            repository.insertTrackPoint(trackPoint)
            trackPoints.clear()
        }

        checkStationAchievement(virtualDistance, update)
    }

    private suspend fun checkStationAchievement(
        virtualDistance: Double,
        update: LocationUpdate
    ) {
        val sessionId = currentSessionId ?: return
        val currentStation = TokaidoData.getStationByDistance(virtualDistance)

        val achievedStations = repository.getAchievedStations()
        val isFirstTime = currentStation.number !in achievedStations

        if (isFirstTime && virtualDistance >= currentStation.distanceFromStart) {
            val achievement = StationAchievement(
                sessionId = sessionId,
                stationNumber = currentStation.number,
                stationName = currentStation.name,
                achievedTime = update.timestamp,
                realLatitude = update.latitude,
                realLongitude = update.longitude,
                isFirstTime = true
            )
            repository.insertAchievement(achievement)
        }
    }

    suspend fun endSession(): Long? {
        val sessionId = currentSessionId ?: return null

        val endTime = System.currentTimeMillis()
        val totalDistance = locationTracker.getTotalDistance()
        val duration = (endTime - sessionStartTime) / 1000
        val virtualDistance = DistanceCalculator.realToVirtualDistance(totalDistance)

        val lastLocation = locationTracker.getLastKnownLocation()

        val session = WalkingSession(
            id = sessionId,
            startTime = sessionStartTime,
            endTime = endTime,
            totalDistance = totalDistance,
            totalDuration = duration,
            virtualDistance = virtualDistance,
            startStationNumber = TokaidoData.getStationByDistance(startVirtualDistance).number,
            endStationNumber = TokaidoData.getStationByDistance(startVirtualDistance + virtualDistance).number,
            startLatitude = lastLocation?.latitude ?: 0.0,
            startLongitude = lastLocation?.longitude ?: 0.0,
            endLatitude = lastLocation?.latitude ?: 0.0,
            endLongitude = lastLocation?.longitude ?: 0.0,
            averageSpeed = DistanceCalculator.calculateSpeed(totalDistance, duration),
            calories = DistanceCalculator.estimateCalories(totalDistance),
            steps = 0
        )

        repository.updateSession(session)

        trackPoints.forEach { repository.insertTrackPoint(it) }
        trackPoints.clear()

        repository.updateProgress(
            distance = totalDistance,
            virtualDistance = virtualDistance,
            duration = duration,
            stationNumber = session.endStationNumber,
            calories = session.calories
        )

        currentSessionId = null
        return sessionId
    }

    fun getLocationUpdates() = locationTracker.getLocationUpdates()

    suspend fun createSession(): Long {
        val session = WalkingSession(
            startTime = System.currentTimeMillis(),
            endTime = System.currentTimeMillis(),
            totalDistance = 0.0,
            totalDuration = 0,
            virtualDistance = 0.0,
            startStationNumber = 0,
            endStationNumber = 0,
            startLatitude = 0.0,
            startLongitude = 0.0,
            endLatitude = 0.0,
            endLongitude = 0.0,
            averageSpeed = 0.0
        )
        currentSessionId = repository.insertSession(session)
        return currentSessionId!!
    }
}