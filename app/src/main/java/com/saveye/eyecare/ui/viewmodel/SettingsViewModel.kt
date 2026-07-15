package com.saveye.eyecare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saveye.eyecare.domain.model.UserSettings
import com.saveye.eyecare.domain.repository.UserSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userSettingsRepository: UserSettingsRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = userSettingsRepository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    fun updateWorkInterval(minutes: Int) {
        viewModelScope.launch {
            userSettingsRepository.updateSettings(settings.value.copy(workIntervalMinutes = minutes))
        }
    }

    fun updateBreakDuration(seconds: Int) {
        viewModelScope.launch {
            userSettingsRepository.updateSettings(settings.value.copy(breakDurationSeconds = seconds))
        }
    }
}
