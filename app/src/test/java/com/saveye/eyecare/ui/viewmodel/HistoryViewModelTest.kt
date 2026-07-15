package com.saveye.eyecare.ui.viewmodel

import app.cash.turbine.test
import com.saveye.eyecare.MainDispatcherRule
import com.saveye.eyecare.domain.model.EyeBreakSession
import com.saveye.eyecare.domain.repository.EyeBreakRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `sessions starts empty then reflects what the repository emits`() = runTest {
        val repository = mockk<EyeBreakRepository>()
        val session = EyeBreakSession(
            id = 1, startTime = 0L, endTime = null,
            intervalMinutes = 20, breakSeconds = 20, completed = false, skipped = false
        )
        every { repository.observeSessions() } returns flowOf(listOf(session))

        val viewModel = HistoryViewModel(repository)

        viewModel.sessions.test {
            assertEquals(emptyList<EyeBreakSession>(), awaitItem())
            assertEquals(listOf(session), awaitItem())
        }
    }
}
