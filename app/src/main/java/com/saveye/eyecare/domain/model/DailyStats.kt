package com.saveye.eyecare.domain.model

data class DailyStats(
    val date: String,
    val totalScreenMinutes: Int,
    val breaksCompleted: Int,
    val breaksSkipped: Int,
    val streakCount: Int
)
