package com.example.tokaidowalk.service

import android.content.Context

fun Context.startWalkingService() {
    LocationTrackingService.startService(this)
}

fun Context.stopWalkingService() {
    LocationTrackingService.stopService(this)
}