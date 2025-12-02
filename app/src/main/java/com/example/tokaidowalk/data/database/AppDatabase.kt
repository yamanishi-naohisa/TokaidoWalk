package com.example.tokaidowalk.data.database

import android.content.Context
import androidx.room.*
import java.util.Date

@Database(
    entities = [
        WalkingSession::class,
        GpsTrackPoint::class,
        StationAchievement::class,
        UserProgress::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun walkingSessionDao(): WalkingSessionDao
    abstract fun gpsTrackPointDao(): GpsTrackPointDao
    abstract fun stationAchievementDao(): StationAchievementDao
    abstract fun userProgressDao(): UserProgressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tokaido_walk_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}