package com.saveye.eyecare.data.repository

import com.saveye.eyecare.data.local.dao.EyeBreakSessionDao
import com.saveye.eyecare.data.local.entity.EyeBreakSessionEntity
import com.saveye.eyecare.domain.model.EyeBreakSession
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EyeBreakRepositoryImplTest {

    private lateinit var dao: EyeBreakSessionDao
    private lateinit var repository: EyeBreakRepositoryImpl

    @Before
    fun setUp() {
        dao = mockk()
        repository = EyeBreakRepositoryImpl(dao)
    }

    @Test
    fun `observeSessions maps entities to domain models`() = runTest {
        val entity = EyeBreakSessionEntity(
            id = 1, startTime = 0L, endTime = null,
            intervalMinutes = 20, breakSeconds = 20, completed = false, skipped = false
        )
        every { dao.observeAll() } returns flowOf(listOf(entity))

        val result = repository.observeSessions().first()

        assertEquals(1, result.size)
        assertEquals(entity.id, result.first().id)
    }

    @Test
    fun `observeSessionsForDay delegates the day boundaries to the dao`() = runTest {
        val entity = EyeBreakSessionEntity(
            id = 2, startTime = 500L, endTime = 600L,
            intervalMinutes = 20, breakSeconds = 20, completed = true, skipped = false
        )
        every { dao.observeForDay(100L, 900L) } returns flowOf(listOf(entity))

        val result = repository.observeSessionsForDay(100L, 900L).first()

        assertEquals(1, result.size)
    }

    @Test
    fun `startSession inserts a fresh unfinished entity`() = runTest {
        val captured = slot<EyeBreakSessionEntity>()
        coEvery { dao.insert(capture(captured)) } returns 42L

        val id = repository.startSession(intervalMinutes = 20, breakSeconds = 20)

        assertEquals(42L, id)
        assertEquals(20, captured.captured.intervalMinutes)
        assertTrue(!captured.captured.completed && !captured.captured.skipped)
        assertEquals(null, captured.captured.endTime)
    }

    @Test
    fun `completeSession marks the session completed with an end time`() = runTest {
        val captured = slot<EyeBreakSessionEntity>()
        coEvery { dao.update(capture(captured)) } returns Unit
        val session = EyeBreakSession(
            id = 5, startTime = 0L, endTime = null,
            intervalMinutes = 20, breakSeconds = 20, completed = false, skipped = false
        )

        repository.completeSession(session)

        assertTrue(captured.captured.completed)
        assertTrue(!captured.captured.skipped)
        assertNotNull(captured.captured.endTime)
    }

    @Test
    fun `skipSession marks the session skipped with an end time`() = runTest {
        val captured = slot<EyeBreakSessionEntity>()
        coEvery { dao.update(capture(captured)) } returns Unit
        val session = EyeBreakSession(
            id = 5, startTime = 0L, endTime = null,
            intervalMinutes = 20, breakSeconds = 20, completed = false, skipped = false
        )

        repository.skipSession(session)

        assertTrue(captured.captured.skipped)
        assertTrue(!captured.captured.completed)
        assertNotNull(captured.captured.endTime)
    }
}
