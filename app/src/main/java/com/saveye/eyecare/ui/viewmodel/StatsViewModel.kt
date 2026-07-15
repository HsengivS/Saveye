package com.saveye.eyecare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saveye.eyecare.domain.model.DailyStats
import com.saveye.eyecare.domain.repository.DailyStatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    dailyStatsRepository: DailyStatsRepository
) : ViewModel() {

    val dailyStats: StateFlow<List<DailyStats>> = dailyStatsRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
