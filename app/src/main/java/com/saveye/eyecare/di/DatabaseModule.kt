package com.saveye.eyecare.di

import android.content.Context
import androidx.room.Room
import com.saveye.eyecare.data.local.AppDatabase
import com.saveye.eyecare.data.local.dao.DailyStatsDao
import com.saveye.eyecare.data.local.dao.EyeBreakSessionDao
import com.saveye.eyecare.data.local.dao.UserSettingsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME).build()

    @Provides
    fun provideEyeBreakSessionDao(db: AppDatabase): EyeBreakSessionDao = db.eyeBreakSessionDao()

    @Provides
    fun provideDailyStatsDao(db: AppDatabase): DailyStatsDao = db.dailyStatsDao()

    @Provides
    fun provideUserSettingsDao(db: AppDatabase): UserSettingsDao = db.userSettingsDao()
}
