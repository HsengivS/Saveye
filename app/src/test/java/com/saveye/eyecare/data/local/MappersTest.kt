package com.saveye.eyecare.data.local

import com.saveye.eyecare.data.local.entity.DailyStatsEntity
import com.saveye.eyecare.data.local.entity.EyeBreakSessionEntity
import com.saveye.eyecare.data.local.entity.UserSettingsEntity
import com.saveye.eyecare.domain.model.NotificationStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class MappersTest {

    @Test
    fun `eye break session entity round trips through the domain model`() {
        val entity = EyeBreakSessionEntity(
            id = 7,
            startTime = 100L,
            endTime = 200L,
            intervalMinutes = 20,
            breakSeconds = 20,
            completed = true,
            skipped = false
        )

        assertEquals(entity, entity.toDomain().toEntity())
    }

    @Test
    fun `daily stats entity round trips through the domain model`() {
        val entity = DailyStatsEntity(date = "2026-07-15", totalScreenMinutes = 42, breaksCompleted = 3, breaksSkipped = 1, streakCount = 5)

        assertEquals(entity, entity.toDomain().toEntity())
    }

    @Test
    fun `user settings entity round trips through the domain model`() {
        val entity = UserSettingsEntity(
            workIntervalMinutes = 25,
            breakDurationSeconds = 30,
            notificationStyle = "GENTLE",
            trackingEnabled = true
        )

        assertEquals(entity, entity.toDomain().toEntity())
    }

    @Test
    fun `unrecognized notification style falls back to default instead of crashing`() {
        val entity = UserSettingsEntity(notificationStyle = "not-a-real-style")

        assertEquals(NotificationStyle.DEFAULT, entity.toDomain().notificationStyle)
    }
}
