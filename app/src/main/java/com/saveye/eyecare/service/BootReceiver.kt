package com.saveye.eyecare.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.saveye.eyecare.domain.repository.UserSettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var userSettingsRepository: UserSettingsRepository

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (userSettingsRepository.getSettings().trackingEnabled) {
                    ContextCompat.startForegroundService(
                        context,
                        Intent(context, TrackingForegroundService::class.java)
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
