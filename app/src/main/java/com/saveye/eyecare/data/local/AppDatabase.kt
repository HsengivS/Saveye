package com.saveye.eyecare.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.saveye.eyecare.data.local.dao.DailyStatsDao
import com.saveye.eyecare.data.local.dao.EyeBreakSessionDao
import com.saveye.eyecare.data.local.dao.UserSettingsDao
import com.saveye.eyecare.data.local.entity.DailyStatsEntity
import com.saveye.eyecare.data.local.entity.EyeBreakSessionEntity
import com.saveye.eyecare.data.local.entity.UserSettingsEntity

@Database(
    entities = [EyeBreakSessionEntity::class, DailyStatsEntity::class, UserSettingsEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eyeBreakSessionDao(): EyeBreakSessionDao
    abstract fun dailyStatsDao(): DailyStatsDao
    abstract fun userSettingsDao(): UserSettingsDao

    companion object {
        const val DATABASE_NAME = "saveye.db"
    }
}
