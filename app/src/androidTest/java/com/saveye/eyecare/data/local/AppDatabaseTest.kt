package com.saveye.eyecare.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.saveye.eyecare.data.local.entity.DailyStatsEntity
import com.saveye.eyecare.data.local.entity.EyeBreakSessionEntity
import com.saveye.eyecare.data.local.entity.UserSettingsEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndReadEyeBreakSession() = runTest {
        val dao = db.eyeBreakSessionDao()
        val id = dao.insert(
            EyeBreakSessionEntity(
                startTime = 1000L,
                endTime = null,
                intervalMinutes = 20,
                breakSeconds = 20,
                completed = false,
                skipped = false
            )
        )

        val sessions = dao.observeAll().first()
        assertEquals(1, sessions.size)
        assertEquals(id, sessions.first().id)
    }

    @Test
    fun upsertAndReadDailyStats() = runTest {
        val dao = db.dailyStatsDao()
        dao.upsert(DailyStatsEntity("2026-07-15", totalScreenMinutes = 42, breaksCompleted = 2, breaksSkipped = 1, streakCount = 3))

        val stats = dao.observeForDate("2026-07-15").first()
        assertEquals(42, stats?.totalScreenMinutes)
    }

    @Test
    fun upsertAndReadUserSettings() = runTest {
        val dao = db.userSettingsDao()
        dao.upsert(UserSettingsEntity(workIntervalMinutes = 25, breakDurationSeconds = 30, trackingEnabled = true))

        val settings = dao.observe().first()
        assertEquals(25, settings?.workIntervalMinutes)
        assertEquals(true, settings?.trackingEnabled)
    }
}
