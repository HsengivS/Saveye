package com.saveye.eyecare.ui.viewmodel

import app.cash.turbine.test
import com.saveye.eyecare.MainDispatcherRule
import com.saveye.eyecare.domain.model.DailyStats
import com.saveye.eyecare.domain.repository.DailyStatsRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class StatsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `dailyStats starts empty then reflects what the repository emits`() = runTest {
        val repository = mockk<DailyStatsRepository>()
        val stats = DailyStats(date = "2026-07-15", totalScreenMinutes = 42, breaksCompleted = 2, breaksSkipped = 1, streakCount = 3)
        every { repository.observeAll() } returns flowOf(listOf(stats))

        val viewModel = StatsViewModel(repository)

        viewModel.dailyStats.test {
            assertEquals(emptyList<DailyStats>(), awaitItem())
            assertEquals(listOf(stats), awaitItem())
        }
    }
}
