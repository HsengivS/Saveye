package com.saveye.eyecare.data.repository

import com.saveye.eyecare.data.local.dao.DailyStatsDao
import com.saveye.eyecare.data.local.entity.DailyStatsEntity
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DailyStatsRepositoryImplTest {

    private lateinit var dao: DailyStatsDao
    private lateinit var repository: DailyStatsRepositoryImpl

    @Before
    fun setUp() {
        dao = mockk()
        repository = DailyStatsRepositoryImpl(dao)
    }

    @Test
    fun `recordBreakCompleted increments an existing row`() = runTest {
        coEvery { dao.getForDate("2026-07-15") } returns DailyStatsEntity("2026-07-15", 10, 2, 1, 3)
        val captured = slot<DailyStatsEntity>()
        coEvery { dao.upsert(capture(captured)) } returns Unit

        repository.recordBreakCompleted("2026-07-15")

        assertEquals(3, captured.captured.breaksCompleted)
    }

    @Test
    fun `recordBreakCompleted creates a fresh row when none exists yet`() = runTest {
        coEvery { dao.getForDate("2026-07-15") } returns null
        val captured = slot<DailyStatsEntity>()
        coEvery { dao.upsert(capture(captured)) } returns Unit

        repository.recordBreakCompleted("2026-07-15")

        assertEquals(1, captured.captured.breaksCompleted)
        assertEquals(0, captured.captured.totalScreenMinutes)
    }

    @Test
    fun `recordBreakSkipped increments the skipped count`() = runTest {
        coEvery { dao.getForDate("2026-07-15") } returns DailyStatsEntity("2026-07-15", 10, 2, 1, 3)
        val captured = slot<DailyStatsEntity>()
        coEvery { dao.upsert(capture(captured)) } returns Unit

        repository.recordBreakSkipped("2026-07-15")

        assertEquals(2, captured.captured.breaksSkipped)
    }

    @Test
    fun `updateScreenMinutes overwrites the total for the day`() = runTest {
        coEvery { dao.getForDate("2026-07-15") } returns DailyStatsEntity("2026-07-15", 10, 2, 1, 3)
        val captured = slot<DailyStatsEntity>()
        coEvery { dao.upsert(capture(captured)) } returns Unit

        repository.updateScreenMinutes("2026-07-15", 55)

        assertEquals(55, captured.captured.totalScreenMinutes)
    }
}
