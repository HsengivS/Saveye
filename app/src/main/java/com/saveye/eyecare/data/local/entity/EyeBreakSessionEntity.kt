package com.saveye.eyecare.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "eye_break_sessions")
data class EyeBreakSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,
    val endTime: Long?,
    val intervalMinutes: Int,
    val breakSeconds: Int,
    val completed: Boolean,
    val skipped: Boolean
)
