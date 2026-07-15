package com.saveye.eyecare.ui.viewmodel

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saveye.eyecare.domain.model.UserSettings
import com.saveye.eyecare.domain.repository.UserSettingsRepository
import com.saveye.eyecare.service.TrackingForegroundService
import com.saveye.eyecare.service.TrackingScheduler
import com.saveye.eyecare.service.UsageStatsPermission
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimerViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val userSettingsRepository: UserSettingsRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = userSettingsRepository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    fun hasUsageAccess(): Boolean = UsageStatsPermission.hasAccess(appContext)

    fun setTrackingEnabled(enabled: Boolean) {
        viewModelScope.launch { userSettingsRepository.setTrackingEnabled(enabled) }

        val serviceIntent = Intent(appContext, TrackingForegroundService::class.java)
        if (enabled) {
            ContextCompat.startForegroundService(appContext, serviceIntent)
        } else {
            TrackingScheduler.stop(appContext)
            appContext.stopService(serviceIntent)
        }
    }
}
