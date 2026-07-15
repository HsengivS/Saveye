package com.saveye.eyecare.domain.repository

import com.saveye.eyecare.domain.model.DailyStats
import kotlinx.coroutines.flow.Flow

interface DailyStatsRepository {
    fun observeForDate(date: String): Flow<DailyStats?>
    fun observeAll(): Flow<List<DailyStats>>
    suspend fun recordBreakCompleted(date: String)
    suspend fun recordBreakSkipped(date: String)
    suspend fun updateScreenMinutes(date: String, totalMinutes: Int)
}
