package com.saveye.eyecare.data.repository

import com.saveye.eyecare.data.local.dao.EyeBreakSessionDao
import com.saveye.eyecare.data.local.entity.EyeBreakSessionEntity
import com.saveye.eyecare.data.local.toDomain
import com.saveye.eyecare.data.local.toEntity
import com.saveye.eyecare.domain.model.EyeBreakSession
import com.saveye.eyecare.domain.repository.EyeBreakRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class EyeBreakRepositoryImpl @Inject constructor(
    private val dao: EyeBreakSessionDao
) : EyeBreakRepository {

    override fun observeSessions(): Flow<List<EyeBreakSession>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeSessionsForDay(startOfDay: Long, endOfDay: Long): Flow<List<EyeBreakSession>> =
        dao.observeForDay(startOfDay, endOfDay).map { list -> list.map { it.toDomain() } }

    override suspend fun startSession(intervalMinutes: Int, breakSeconds: Int): Long =
        withContext(Dispatchers.IO) {
            dao.insert(
                EyeBreakSessionEntity(
                    startTime = System.currentTimeMillis(),
                    endTime = null,
                    intervalMinutes = intervalMinutes,
                    breakSeconds = breakSeconds,
                    completed = false,
                    skipped = false
                )
            )
        }

    override suspend fun completeSession(session: EyeBreakSession) = withContext(Dispatchers.IO) {
        dao.update(
            session.copy(endTime = System.currentTimeMillis(), completed = true, skipped = false).toEntity()
        )
    }

    override suspend fun skipSession(session: EyeBreakSession) = withContext(Dispatchers.IO) {
        dao.update(
            session.copy(endTime = System.currentTimeMillis(), completed = false, skipped = true).toEntity()
        )
    }
}
