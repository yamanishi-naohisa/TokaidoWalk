package com.example.tokaidowalk.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            "ACTION_STOP_SERVICE" -> {
                context?.let {
                    LocationTrackingService.stopService(it)
                }
            }
        }
    }
}