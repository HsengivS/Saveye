package com.saveye.eyecare.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.saveye.eyecare.data.local.entity.EyeBreakSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EyeBreakSessionDao {
    @Insert
    suspend fun insert(session: EyeBreakSessionEntity): Long

    @Update
    suspend fun update(session: EyeBreakSessionEntity)

    @Query("SELECT * FROM eye_break_sessions ORDER BY startTime DESC")
    fun observeAll(): Flow<List<EyeBreakSessionEntity>>

    @Query("SELECT * FROM eye_break_sessions WHERE startTime BETWEEN :startOfDay AND :endOfDay ORDER BY startTime DESC")
    fun observeForDay(startOfDay: Long, endOfDay: Long): Flow<List<EyeBreakSessionEntity>>

    @Query("SELECT * FROM eye_break_sessions WHERE id = :id")
    suspend fun getById(id: Long): EyeBreakSessionEntity?
}
