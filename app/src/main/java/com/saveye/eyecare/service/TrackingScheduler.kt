package com.saveye.eyecare.service

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * WorkManager's PeriodicWorkRequest has a 15-minute floor, too coarse for a ~1-minute
 * threshold check. A self-rescheduling OneTimeWorkRequest chain (each run enqueues the
 * next one) achieves short polling without that floor.
 */
object TrackingScheduler {

    val CHECK_INTERVAL_MILLIS = TimeUnit.MINUTES.toMillis(1)

    fun start(context: Context) {
        scheduleNextCheck(context, initialDelayMillis = 0)
    }

    fun stop(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(ScreenTimeCheckWorker.WORK_NAME)
    }

    fun scheduleNextCheck(context: Context, initialDelayMillis: Long = CHECK_INTERVAL_MILLIS) {
        val request = OneTimeWorkRequestBuilder<ScreenTimeCheckWorker>()
            .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(ScreenTimeCheckWorker.WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }
}
