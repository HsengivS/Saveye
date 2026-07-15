package com.saveye.eyecare.data.local.entity

import androidx.room.Entity

@Entity(tableName = "daily_stats", primaryKeys = ["date"])
data class DailyStatsEntity(
    val date: String,
    val totalScreenMinutes: Int,
    val breaksCompleted: Int,
    val breaksSkipped: Int,
    val streakCount: Int
)
