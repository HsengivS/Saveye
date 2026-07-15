package com.saveye.eyecare.service

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.saveye.eyecare.domain.repository.DailyStatsRepository
import com.saveye.eyecare.domain.repository.UserSettingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@HiltWorker
class ScreenTimeCheckWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val userSettingsRepository: UserSettingsRepository,
    private val dailyStatsRepository: DailyStatsRepository
) : CoroutineWorker(context, params) {

    private val screenTimeTracker = ScreenTimeTracker(context)
    private val nudgeNotifier = NudgeNotifier(context)

    override suspend fun doWork(): Result {
        val settings = userSettingsRepository.getSettings()
        if (!settings.trackingEnabled) return Result.success()

        if (UsageStatsPermission.hasAccess(applicationContext)) {
            val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val cycleStart = prefs.getLong(KEY_CYCLE_START, 0L).let { stored ->
                if (stored == 0L) System.currentTimeMillis().also {
                    prefs.edit().putLong(KEY_CYCLE_START, it).apply()
                } else stored
            }

            val foregroundMillis = screenTimeTracker.foregroundMillisSince(cycleStart)
            val thresholdMillis = TimeUnit.MINUTES.toMillis(settings.workIntervalMinutes.toLong())

            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            dailyStatsRepository.updateScreenMinutes(
                today,
                TimeUnit.MILLISECONDS.toMinutes(foregroundMillis).toInt()
            )

            if (foregroundMillis >= thresholdMillis) {
                nudgeNotifier.notifyBreakDue(settings.breakDurationSeconds)
                // Reset so the next threshold is measured fresh after this nudge.
                prefs.edit().putLong(KEY_CYCLE_START, System.currentTimeMillis()).apply()
            }
        }

        TrackingScheduler.scheduleNextCheck(applicationContext)
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "screen_time_check_worker"
        private const val PREFS_NAME = "screen_time_worker_prefs"
        private const val KEY_CYCLE_START = "cycle_start"
    }
}
