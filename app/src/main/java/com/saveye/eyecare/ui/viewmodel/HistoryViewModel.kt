package com.saveye.eyecare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saveye.eyecare.domain.model.EyeBreakSession
import com.saveye.eyecare.domain.repository.EyeBreakRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    eyeBreakRepository: EyeBreakRepository
) : ViewModel() {

    val sessions: StateFlow<List<EyeBreakSession>> = eyeBreakRepository.observeSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
