package com.saveye.eyecare.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val workIntervalMinutes: Int = 20,
    val breakDurationSeconds: Int = 20,
    val notificationStyle: String = "DEFAULT",
    val trackingEnabled: Boolean = false
) {
    companion object {
        const val SINGLETON_ID = 0
    }
}
