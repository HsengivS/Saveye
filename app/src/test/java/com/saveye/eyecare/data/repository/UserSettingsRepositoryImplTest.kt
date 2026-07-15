package com.saveye.eyecare.data.repository

import com.saveye.eyecare.data.local.dao.UserSettingsDao
import com.saveye.eyecare.data.local.entity.UserSettingsEntity
import com.saveye.eyecare.domain.model.UserSettings
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UserSettingsRepositoryImplTest {

    private lateinit var dao: UserSettingsDao
    private lateinit var repository: UserSettingsRepositoryImpl

    @Before
    fun setUp() {
        dao = mockk()
        repository = UserSettingsRepositoryImpl(dao)
    }

    @Test
    fun `getSettings returns defaults when no row is stored yet`() = runTest {
        coEvery { dao.get() } returns null

        assertEquals(UserSettings(), repository.getSettings())
    }

    @Test
    fun `getSettings maps the stored row`() = runTest {
        coEvery { dao.get() } returns UserSettingsEntity(workIntervalMinutes = 25, breakDurationSeconds = 30, trackingEnabled = true)

        val settings = repository.getSettings()

        assertEquals(25, settings.workIntervalMinutes)
        assertTrue(settings.trackingEnabled)
    }

    @Test
    fun `setTrackingEnabled preserves the other fields`() = runTest {
        coEvery { dao.get() } returns UserSettingsEntity(workIntervalMinutes = 25, breakDurationSeconds = 30, trackingEnabled = false)
        val captured = slot<UserSettingsEntity>()
        coEvery { dao.upsert(capture(captured)) } returns Unit

        repository.setTrackingEnabled(true)

        assertTrue(captured.captured.trackingEnabled)
        assertEquals(25, captured.captured.workIntervalMinutes)
        assertEquals(30, captured.captured.breakDurationSeconds)
    }
}
