package com.saveye.eyecare.domain.repository

import com.saveye.eyecare.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface UserSettingsRepository {
    fun observeSettings(): Flow<UserSettings>
    suspend fun getSettings(): UserSettings
    suspend fun updateSettings(settings: UserSettings)
    suspend fun setTrackingEnabled(enabled: Boolean)
}
