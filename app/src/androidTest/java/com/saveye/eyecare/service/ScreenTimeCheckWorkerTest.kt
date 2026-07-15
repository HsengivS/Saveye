package com.saveye.eyecare.service

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.saveye.eyecare.domain.model.DailyStats
import com.saveye.eyecare.domain.model.UserSettings
import com.saveye.eyecare.domain.repository.DailyStatsRepository
import com.saveye.eyecare.domain.repository.UserSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The worker's constructor is public regardless of the @HiltWorker/@AssistedInject
 * annotations, so it can be instantiated directly with fake repositories here -
 * no Hilt component or real Room database needed.
 */
@RunWith(AndroidJUnit4::class)
class ScreenTimeCheckWorkerTest {

    private class FakeUserSettingsRepository(private val settings: UserSettings) : UserSettingsRepository {
        override fun observeSettings(): Flow<UserSettings> = flowOf(settings)
        override suspend fun getSettings(): UserSettings = settings
        override suspend fun updateSettings(settings: UserSettings) = Unit
        override suspend fun setTrackingEnabled(enabled: Boolean) = Unit
    }

    private class FakeDailyStatsRepository : DailyStatsRepository {
        var lastUpdatedMinutes: Int? = null

        override fun observeForDate(date: String): Flow<DailyStats?> = flowOf(null)
        override fun observeAll(): Flow<List<DailyStats>> = flowOf(emptyList())
        override suspend fun recordBreakCompleted(date: String) = Unit
        override suspend fun recordBreakSkipped(date: String) = Unit
        override suspend fun updateScreenMinutes(date: String, totalMinutes: Int) {
            lastUpdatedMinutes = totalMinutes
        }
    }

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
    }

    @Test
    fun doWork_succeedsAndSkipsStats_whenTrackingDisabled() = runBlocking {
        val statsRepo = FakeDailyStatsRepository()
        val worker = buildWorker(
            settingsRepo = FakeUserSettingsRepository(UserSettings(trackingEnabled = false)),
            statsRepo = statsRepo
        )

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.success(), result)
        assertNull(statsRepo.lastUpdatedMinutes)
    }

    @Test
    fun doWork_succeeds_whenTrackingEnabledButUsageAccessNotGranted() = runBlocking {
        // Instrumented test processes never have PACKAGE_USAGE_STATS granted by
        // default, matching the real "special permission not yet granted" state.
        val statsRepo = FakeDailyStatsRepository()
        val worker = buildWorker(
            settingsRepo = FakeUserSettingsRepository(UserSettings(trackingEnabled = true)),
            statsRepo = statsRepo
        )

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.success(), result)
        assertNull(statsRepo.lastUpdatedMinutes)
    }

    private fun buildWorker(
        settingsRepo: UserSettingsRepository,
        statsRepo: DailyStatsRepository
    ): ScreenTimeCheckWorker {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val factory = object : WorkerFactory() {
            override fun createWorker(
                appContext: Context,
                workerClassName: String,
                workerParameters: WorkerParameters
            ): ListenableWorker = ScreenTimeCheckWorker(appContext, workerParameters, settingsRepo, statsRepo)
        }
        return TestListenableWorkerBuilder<ScreenTimeCheckWorker>(context)
            .setWorkerFactory(factory)
            .build()
    }
}
