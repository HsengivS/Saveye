package com.saveye.eyecare.domain.repository

import com.saveye.eyecare.domain.model.EyeBreakSession
import kotlinx.coroutines.flow.Flow

interface EyeBreakRepository {
    fun observeSessions(): Flow<List<EyeBreakSession>>
    fun observeSessionsForDay(startOfDay: Long, endOfDay: Long): Flow<List<EyeBreakSession>>
    suspend fun startSession(intervalMinutes: Int, breakSeconds: Int): Long
    suspend fun completeSession(session: EyeBreakSession)
    suspend fun skipSession(session: EyeBreakSession)
}
