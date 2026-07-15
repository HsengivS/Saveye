package com.saveye.eyecare.domain.model

enum class NotificationStyle {
    DEFAULT, GENTLE, URGENT
}

data class UserSettings(
    val workIntervalMinutes: Int = 20,
    val breakDurationSeconds: Int = 20,
    val notificationStyle: NotificationStyle = NotificationStyle.DEFAULT,
    val trackingEnabled: Boolean = false
)
