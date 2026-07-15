package com.saveye.eyecare.domain.model

data class EyeBreakSession(
    val id: Long = 0,
    val startTime: Long,
    val endTime: Long?,
    val intervalMinutes: Int,
    val breakSeconds: Int,
    val completed: Boolean,
    val skipped: Boolean
)
