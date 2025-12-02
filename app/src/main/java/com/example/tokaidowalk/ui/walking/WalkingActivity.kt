package com.example.tokaidowalk.ui.walking

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.tokaidowalk.service.LocationTrackingService
import com.example.tokaidowalk.ui.theme.TokaidoWalkTheme

class WalkingActivity : ComponentActivity() {

    private var locationService: LocationTrackingService? = null
    private var isBound = false

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as LocationTrackingService.LocalBinder
            locationService = binder.getService()
            isBound = true
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            locationService = null
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // サービスを開始
        val intent = Intent(this, LocationTrackingService::class.java)
        intent.action = LocationTrackingService.ACTION_START_TRACKING
        startForegroundService(intent)
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)

        setContent {
            TokaidoWalkTheme {
                WalkingScreen(
                    locationService = locationService,
                    onStopWalking = {
                        stopWalking()
                    }
                )
            }
        }
    }

    private fun stopWalking() {
        locationService?.let { service ->
            val intent = Intent(this, LocationTrackingService::class.java)
            intent.action = LocationTrackingService.ACTION_STOP_TRACKING
            startService(intent)
        }
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
        }
    }
}

