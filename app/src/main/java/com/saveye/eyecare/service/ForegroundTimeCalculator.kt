package com.saveye.eyecare.service

enum class ForegroundEventType { FOREGROUND, BACKGROUND }

data class ForegroundEvent(val type: ForegroundEventType, val timestampMillis: Long)

/**
 * Pure event-accumulation logic used by [ScreenTimeTracker], kept free of Android's
 * UsageEvents type so the continuous-foreground-window algorithm is unit testable
 * without instrumentation.
 */
object ForegroundTimeCalculator {

    fun accumulate(events: List<ForegroundEvent>, nowMillis: Long): Long {
        var lastForegroundStart: Long? = null
        var totalForegroundMillis = 0L

        for (event in events) {
            when (event.type) {
                ForegroundEventType.FOREGROUND -> {
                    if (lastForegroundStart == null) {
                        lastForegroundStart = event.timestampMillis
                    }
                }
                ForegroundEventType.BACKGROUND -> {
                    lastForegroundStart?.let { start ->
                        totalForegroundMillis += event.timestampMillis - start
                    }
                    lastForegroundStart = null
                }
            }
        }
        lastForegroundStart?.let { start ->
            totalForegroundMillis += nowMillis - start
        }
        return totalForegroundMillis
    }
}
