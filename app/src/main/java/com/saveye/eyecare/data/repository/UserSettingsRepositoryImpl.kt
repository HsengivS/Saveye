package com.saveye.eyecare.data.repository

import com.saveye.eyecare.data.local.dao.UserSettingsDao
import com.saveye.eyecare.data.local.toDomain
import com.saveye.eyecare.data.local.toEntity
import com.saveye.eyecare.domain.model.UserSettings
import com.saveye.eyecare.domain.repository.UserSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserSettingsRepositoryImpl @Inject constructor(
    private val dao: UserSettingsDao
) : UserSettingsRepository {

    override fun observeSettings(): Flow<UserSettings> =
        dao.observe().map { it?.toDomain() ?: UserSettings() }

    override suspend fun getSettings(): UserSettings = withContext(Dispatchers.IO) {
        dao.get()?.toDomain() ?: UserSettings()
    }

    override suspend fun updateSettings(settings: UserSettings) = withContext(Dispatchers.IO) {
        dao.upsert(settings.toEntity())
    }

    override suspend fun setTrackingEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        dao.upsert(getSettings().copy(trackingEnabled = enabled).toEntity())
    }
}
