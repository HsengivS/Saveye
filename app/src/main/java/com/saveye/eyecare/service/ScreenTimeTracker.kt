package com.saveye.eyecare.service

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

class ScreenTimeTracker(private val context: Context) {

    private val usageStatsManager: UsageStatsManager by lazy {
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    }

    /**
     * Sums foreground time since [sinceMillis] by walking MOVE_TO_FOREGROUND /
     * MOVE_TO_BACKGROUND events. Event-based accumulation (rather than per-app
     * totalTimeInForeground, which resets at day boundaries) is what lets a
     * continuous 20-minute screen-on window be detected across app switches.
     */
    fun foregroundMillisSince(sinceMillis: Long): Long {
        if (!UsageStatsPermission.hasAccess(context)) return 0L

        val events = usageStatsManager.queryEvents(sinceMillis, System.currentTimeMillis())
        val event = UsageEvents.Event()
        var lastForegroundStart: Long? = null
        var totalForegroundMillis = 0L

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    if (lastForegroundStart == null) {
                        lastForegroundStart = event.timeStamp
                    }
                }
                UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                    lastForegroundStart?.let { start ->
                        totalForegroundMillis += event.timeStamp - start
                    }
                    lastForegroundStart = null
                }
            }
        }
        lastForegroundStart?.let { start ->
            totalForegroundMillis += System.currentTimeMillis() - start
        }
        return totalForegroundMillis
    }
}
