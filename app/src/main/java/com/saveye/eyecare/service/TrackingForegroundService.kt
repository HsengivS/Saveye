package com.saveye.eyecare.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.saveye.eyecare.R
import dagger.hilt.android.AndroidEntryPoint

/**
 * START_STICKY so the OS attempts a restart after the process is killed; the actual
 * screen-time polling lives in [ScreenTimeCheckWorker], not this service's lifecycle,
 * since UsageStatsManager data survives independent of whether this service does.
 */
@AndroidEntryPoint
class TrackingForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(FOREGROUND_NOTIFICATION_ID, buildPersistentNotification())
        TrackingScheduler.start(this)
        return START_STICKY
    }

    private fun buildPersistentNotification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(TRACKING_CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(TRACKING_CHANNEL_ID, "Background tracking status", NotificationManager.IMPORTANCE_MIN)
            )
        }
        return NotificationCompat.Builder(this, TRACKING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_eye)
            .setContentTitle("Saveye is tracking screen time")
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val FOREGROUND_NOTIFICATION_ID = 2001
        const val TRACKING_CHANNEL_ID = "tracking_status_channel"
    }
}
