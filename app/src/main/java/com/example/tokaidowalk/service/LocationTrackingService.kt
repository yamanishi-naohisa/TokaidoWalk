package com.example.tokaidowalk.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.tokaidowalk.R
import com.example.tokaidowalk.TokaidoApplication
import com.example.tokaidowalk.data.database.WalkingRepository
import com.example.tokaidowalk.utils.LocationTracker
import com.example.tokaidowalk.utils.LocationUpdate
import com.example.tokaidowalk.utils.DistanceCalculator
import com.example.tokaidowalk.data.models.TokaidoData
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.catch

class LocationTrackingService : Service() {

    private val binder = LocalBinder()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private lateinit var sessionManager: WalkingSessionManager
    private var isTracking = false
    private var sessionId: Long? = null

    private var currentDistance = 0.0
    private var currentVirtualDistance = 0.0
    private var currentStationName = "日本橋"
    private var startTime = 0L

    private var updateListener: LocationUpdateListener? = null

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "tokaido_walking_channel"
        private const val CHANNEL_NAME = "東海道ウォーキング"

        const val ACTION_START_TRACKING = "START_TRACKING"
        const val ACTION_STOP_TRACKING = "STOP_TRACKING"
        const val ACTION_PAUSE_TRACKING = "PAUSE_TRACKING"

        fun startService(context: Context) {
            val intent = Intent(context, LocationTrackingService::class.java).apply {
                action = ACTION_START_TRACKING
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, LocationTrackingService::class.java).apply {
                action = ACTION_STOP_TRACKING
            }
            context.startService(intent)
        }
    }

    inner class LocalBinder : Binder() {
        fun getService(): LocationTrackingService = this@LocationTrackingService
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        val app = application as TokaidoApplication
        sessionManager = WalkingSessionManager(applicationContext, app.repository)
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_TRACKING -> startTracking()
            ACTION_STOP_TRACKING -> {
                stopTracking()
                stopSelf()
            }
            ACTION_PAUSE_TRACKING -> pauseTracking()
        }
        return START_STICKY
    }

    private fun startTracking() {
        if (isTracking) return

        isTracking = true
        startTime = System.currentTimeMillis()

        startForeground(NOTIFICATION_ID, createNotification())

        serviceScope.launch {
            try {
                if (!sessionManager.startSession()) {
                    stopTracking()
                    return@launch
                }

                sessionId = sessionManager.createSession()

                sessionManager.getLocationUpdates()
                    .catch { e -> e.printStackTrace() }
                    .collect { update ->
                        handleLocationUpdate(update)
                    }
            } catch (e: Exception) {
                e.printStackTrace()
                stopTracking()
            }
        }
    }

    private suspend fun handleLocationUpdate(update: LocationUpdate) {
        sessionManager.processLocationUpdate(update)

        currentDistance = update.totalDistance
        currentVirtualDistance = DistanceCalculator.realToVirtualDistance(currentDistance)

        val station = TokaidoData.getStationByDistance(currentVirtualDistance)
        currentStationName = station.name

        updateNotification()

        updateListener?.onLocationUpdate(update, currentVirtualDistance, station.name)
    }

    private fun stopTracking() {
        if (!isTracking) return

        isTracking = false

        serviceScope.launch {
            try {
                sessionManager.endSession()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
            stopSelf()
        }
    }

    private fun pauseTracking() {
        // 実装: 一時停止ロジック
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "東海道ウォーキングの進捗を表示"
                setShowBadge(false)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            packageManager.getLaunchIntentForPackage(packageName),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, LocationTrackingService::class.java).apply {
            action = ACTION_STOP_TRACKING
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("東海道ウォーキング中")
            .setContentText(getNotificationText())
            .setSmallIcon(R.drawable.ic_walk)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .addAction(R.drawable.ic_stop, "停止", stopPendingIntent)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun getNotificationText(): String {
        val distance = DistanceCalculator.formatDistance(currentDistance)
        val duration = DistanceCalculator.formatDuration(
            (System.currentTimeMillis() - startTime) / 1000
        )
        return "${currentStationName}付近 • $distance • $duration"
    }

    private fun updateNotification() {
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, createNotification())
    }

    fun setLocationUpdateListener(listener: LocationUpdateListener) {
        this.updateListener = listener
    }

    fun removeLocationUpdateListener() {
        this.updateListener = null
    }

    fun isTracking(): Boolean = isTracking

    fun getCurrentStats(): WalkingStats {
        return WalkingStats(
            distance = currentDistance,
            virtualDistance = currentVirtualDistance,
            stationName = currentStationName,
            duration = (System.currentTimeMillis() - startTime) / 1000
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}

interface LocationUpdateListener {
    fun onLocationUpdate(update: LocationUpdate, virtualDistance: Double, stationName: String)
}

data class WalkingStats(
    val distance: Double,
    val virtualDistance: Double,
    val stationName: String,
    val duration: Long
)