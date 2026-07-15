package com.saveye.eyecare.data.local

import com.saveye.eyecare.data.local.entity.DailyStatsEntity
import com.saveye.eyecare.data.local.entity.EyeBreakSessionEntity
import com.saveye.eyecare.data.local.entity.UserSettingsEntity
import com.saveye.eyecare.domain.model.DailyStats
import com.saveye.eyecare.domain.model.EyeBreakSession
import com.saveye.eyecare.domain.model.NotificationStyle
import com.saveye.eyecare.domain.model.UserSettings

fun EyeBreakSessionEntity.toDomain() = EyeBreakSession(
    id = id,
    startTime = startTime,
    endTime = endTime,
    intervalMinutes = intervalMinutes,
    breakSeconds = breakSeconds,
    completed = completed,
    skipped = skipped
)

fun EyeBreakSession.toEntity() = EyeBreakSessionEntity(
    id = id,
    startTime = startTime,
    endTime = endTime,
    intervalMinutes = intervalMinutes,
    breakSeconds = breakSeconds,
    completed = completed,
    skipped = skipped
)

fun DailyStatsEntity.toDomain() = DailyStats(
    date = date,
    totalScreenMinutes = totalScreenMinutes,
    breaksCompleted = breaksCompleted,
    breaksSkipped = breaksSkipped,
    streakCount = streakCount
)

fun DailyStats.toEntity() = DailyStatsEntity(
    date = date,
    totalScreenMinutes = totalScreenMinutes,
    breaksCompleted = breaksCompleted,
    breaksSkipped = breaksSkipped,
    streakCount = streakCount
)

fun UserSettingsEntity.toDomain() = UserSettings(
    workIntervalMinutes = workIntervalMinutes,
    breakDurationSeconds = breakDurationSeconds,
    notificationStyle = runCatching { NotificationStyle.valueOf(notificationStyle) }
        .getOrDefault(NotificationStyle.DEFAULT),
    trackingEnabled = trackingEnabled
)

fun UserSettings.toEntity() = UserSettingsEntity(
    workIntervalMinutes = workIntervalMinutes,
    breakDurationSeconds = breakDurationSeconds,
    notificationStyle = notificationStyle.name,
    trackingEnabled = trackingEnabled
)
