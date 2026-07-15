package com.saveye.eyecare.data.repository

import com.saveye.eyecare.data.local.dao.DailyStatsDao
import com.saveye.eyecare.data.local.entity.DailyStatsEntity
import com.saveye.eyecare.data.local.toDomain
import com.saveye.eyecare.domain.model.DailyStats
import com.saveye.eyecare.domain.repository.DailyStatsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class DailyStatsRepositoryImpl @Inject constructor(
    private val dao: DailyStatsDao
) : DailyStatsRepository {

    override fun observeForDate(date: String): Flow<DailyStats?> =
        dao.observeForDate(date).map { it?.toDomain() }

    override fun observeAll(): Flow<List<DailyStats>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun recordBreakCompleted(date: String) = withContext(Dispatchers.IO) {
        val current = dao.getForDate(date) ?: DailyStatsEntity(date, 0, 0, 0, 0)
        dao.upsert(current.copy(breaksCompleted = current.breaksCompleted + 1))
    }

    override suspend fun recordBreakSkipped(date: String) = withContext(Dispatchers.IO) {
        val current = dao.getForDate(date) ?: DailyStatsEntity(date, 0, 0, 0, 0)
        dao.upsert(current.copy(breaksSkipped = current.breaksSkipped + 1))
    }

    override suspend fun updateScreenMinutes(date: String, totalMinutes: Int) = withContext(Dispatchers.IO) {
        val current = dao.getForDate(date) ?: DailyStatsEntity(date, 0, 0, 0, 0)
        dao.upsert(current.copy(totalScreenMinutes = totalMinutes))
    }
}
