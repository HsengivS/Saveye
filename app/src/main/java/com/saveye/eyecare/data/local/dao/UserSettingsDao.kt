package com.saveye.eyecare.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.saveye.eyecare.data.local.entity.UserSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserSettingsDao {
    @Upsert
    suspend fun upsert(settings: UserSettingsEntity)

    @Query("SELECT * FROM user_settings WHERE id = ${UserSettingsEntity.SINGLETON_ID}")
    fun observe(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = ${UserSettingsEntity.SINGLETON_ID}")
    suspend fun get(): UserSettingsEntity?
}
