package com.example.tokaidowalk.service

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder

class ServiceConnectionHelper(
    private val context: Context,
    private val onConnected: (LocationTrackingService) -> Unit,
    private val onDisconnected: () -> Unit
) {

    private var service: LocationTrackingService? = null
    private var isBound = false

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val localBinder = binder as LocationTrackingService.LocalBinder
            service = localBinder.getService()
            isBound = true
            service?.let { onConnected(it) }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            isBound = false
            onDisconnected()
        }
    }

    fun bind() {
        val intent = Intent(context, LocationTrackingService::class.java)
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun unbind() {
        if (isBound) {
            context.unbindService(serviceConnection)
            isBound = false
        }
    }

    fun getService(): LocationTrackingService? = service

    fun isBound(): Boolean = isBound
}