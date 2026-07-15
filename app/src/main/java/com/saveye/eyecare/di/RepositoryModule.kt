package com.saveye.eyecare.di

import com.saveye.eyecare.data.repository.DailyStatsRepositoryImpl
import com.saveye.eyecare.data.repository.EyeBreakRepositoryImpl
import com.saveye.eyecare.data.repository.UserSettingsRepositoryImpl
import com.saveye.eyecare.domain.repository.DailyStatsRepository
import com.saveye.eyecare.domain.repository.EyeBreakRepository
import com.saveye.eyecare.domain.repository.UserSettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindEyeBreakRepository(impl: EyeBreakRepositoryImpl): EyeBreakRepository

    @Binds
    @Singleton
    abstract fun bindDailyStatsRepository(impl: DailyStatsRepositoryImpl): DailyStatsRepository

    @Binds
    @Singleton
    abstract fun bindUserSettingsRepository(impl: UserSettingsRepositoryImpl): UserSettingsRepository
}
