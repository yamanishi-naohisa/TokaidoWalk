package com.example.tokaidowalk.utils

import android.location.Location

object DistanceCalculator {

    fun calculateDistance(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0].toDouble()
    }

    fun realToVirtualDistance(realDistanceMeters: Double): Double {
        return realDistanceMeters / 1000.0
    }

    fun calculateSpeed(distanceMeters: Double, durationSeconds: Long): Double {
        return if (durationSeconds > 0) {
            distanceMeters / durationSeconds
        } else {
            0.0
        }
    }

    fun calculatePace(distanceMeters: Double, durationSeconds: Long): Double {
        val distanceKm = distanceMeters / 1000.0
        return if (distanceKm > 0) {
            (durationSeconds / 60.0) / distanceKm
        } else {
            0.0
        }
    }

    fun estimateCalories(distanceMeters: Double, weightKg: Double = 60.0): Int {
        val distanceKm = distanceMeters / 1000.0
        return (distanceKm * weightKg * 0.5).toInt()
    }

    fun formatDistance(meters: Double): String {
        return when {
            meters < 1000 -> "${meters.toInt()}m"
            else -> "${"%.2f".format(meters / 1000.0)}km"
        }
    }

    fun formatDuration(seconds: Long): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60

        return when {
            hours > 0 -> "${hours}時間${minutes}分"
            minutes > 0 -> "${minutes}分${secs}秒"
            else -> "${secs}秒"
        }
    }
}