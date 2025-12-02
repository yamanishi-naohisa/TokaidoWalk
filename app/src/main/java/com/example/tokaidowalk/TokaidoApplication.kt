package com.example.tokaidowalk

import android.app.Application
import com.example.tokaidowalk.data.database.AppDatabase
import com.example.tokaidowalk.data.database.WalkingRepository
import org.osmdroid.config.Configuration

class TokaidoApplication : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { WalkingRepository(database) }

    override fun onCreate() {
        super.onCreate()
        // osmdroidの初期化
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = packageName
    }
}