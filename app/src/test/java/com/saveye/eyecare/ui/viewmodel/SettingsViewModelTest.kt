package com.saveye.eyecare.ui.viewmodel

import app.cash.turbine.test
import com.saveye.eyecare.MainDispatcherRule
import com.saveye.eyecare.domain.model.UserSettings
import com.saveye.eyecare.domain.repository.UserSettingsRepository
import io.mockk.any
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `updateWorkInterval persists the new interval while keeping other fields`() = runTest {
        val repository = mockk<UserSettingsRepository>()
        every { repository.observeSettings() } returns flowOf(UserSettings(workIntervalMinutes = 20, breakDurationSeconds = 45))
        val captured = slot<UserSettings>()
        coEvery { repository.updateSettings(capture(captured)) } returns Unit

        val viewModel = SettingsViewModel(repository)

        viewModel.settings.test {
            awaitItem() // initial default
            assertEquals(20, awaitItem().workIntervalMinutes) // repository value now collected

            viewModel.updateWorkInterval(25)

            coVerify { repository.updateSettings(any()) }
            assertEquals(25, captured.captured.workIntervalMinutes)
            assertEquals(45, captured.captured.breakDurationSeconds)
        }
    }

    @Test
    fun `updateBreakDuration persists the new duration while keeping other fields`() = runTest {
        val repository = mockk<UserSettingsRepository>()
        every { repository.observeSettings() } returns flowOf(UserSettings(workIntervalMinutes = 15, breakDurationSeconds = 20))
        val captured = slot<UserSettings>()
        coEvery { repository.updateSettings(capture(captured)) } returns Unit

        val viewModel = SettingsViewModel(repository)

        viewModel.settings.test {
            awaitItem() // initial default
            assertEquals(20, awaitItem().breakDurationSeconds) // repository value now collected

            viewModel.updateBreakDuration(40)

            coVerify { repository.updateSettings(any()) }
            assertEquals(40, captured.captured.breakDurationSeconds)
            assertEquals(15, captured.captured.workIntervalMinutes)
        }
    }
}
