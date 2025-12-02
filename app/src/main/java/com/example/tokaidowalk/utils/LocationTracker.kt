package com.example.tokaidowalk.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class LocationTracker(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private var lastLocation: Location? = null
    private var totalDistance: Double = 0.0

    companion object {
        const val UPDATE_INTERVAL = 5000L
        const val FASTEST_INTERVAL = 2000L
        const val MIN_DISTANCE = 5.0

        val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }

    fun hasLocationPermission(): Boolean {
        return REQUIRED_PERMISSIONS.all { permission ->
            ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    fun getLocationUpdates(): Flow<LocationUpdate> = callbackFlow {
        if (!hasLocationPermission()) {
            close(SecurityException("Location permission not granted"))
            return@callbackFlow
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            UPDATE_INTERVAL
        ).apply {
            setMinUpdateIntervalMillis(FASTEST_INTERVAL)
            setWaitForAccurateLocation(false)
        }.build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.locations.forEach { location ->
                    val update = processLocation(location)
                    trySend(update)
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )

        awaitClose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    private fun processLocation(location: Location): LocationUpdate {
        val distance = if (lastLocation != null) {
            lastLocation!!.distanceTo(location).toDouble()
        } else {
            0.0
        }

        val validDistance = if (distance >= MIN_DISTANCE) {
            totalDistance += distance
            distance
        } else {
            0.0
        }

        lastLocation = location

        return LocationUpdate(
            latitude = location.latitude,
            longitude = location.longitude,
            altitude = location.altitude,
            accuracy = location.accuracy,
            speed = location.speed,
            timestamp = location.time,
            distance = validDistance,
            totalDistance = totalDistance
        )
    }

    fun reset() {
        lastLocation = null
        totalDistance = 0.0
    }

    fun getTotalDistance(): Double = totalDistance

    @SuppressLint("MissingPermission")
    suspend fun getLastKnownLocation(): Location? {
        if (!hasLocationPermission()) return null

        return try {
            fusedLocationClient.lastLocation.await()
        } catch (e: Exception) {
            null
        }
    }
}

data class LocationUpdate(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val accuracy: Float,
    val speed: Float,
    val timestamp: Long,
    val distance: Double,
    val totalDistance: Double
)

suspend fun <T> com.google.android.gms.tasks.Task<T>.await(): T? {
    return try {
        com.google.android.gms.tasks.Tasks.await(this)
    } catch (e: Exception) {
        null
    }
}