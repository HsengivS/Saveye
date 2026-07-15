package com.saveye.eyecare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.saveye.eyecare.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        LabeledStepper(
            label = "Work interval (minutes)",
            value = settings.workIntervalMinutes,
            step = 5,
            range = 5..60,
            onChange = viewModel::updateWorkInterval
        )

        LabeledStepper(
            label = "Break duration (seconds)",
            value = settings.breakDurationSeconds,
            step = 5,
            range = 10..60,
            onChange = viewModel::updateBreakDuration
        )
    }
}

@Composable
private fun LabeledStepper(
    label: String,
    value: Int,
    step: Int,
    range: IntRange,
    onChange: (Int) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onChange((value - step).coerceIn(range)) }) {
                Text("-")
            }
            Text(value.toString(), modifier = Modifier.padding(horizontal = 16.dp))
            IconButton(onClick = { onChange((value + step).coerceIn(range)) }) {
                Text("+")
            }
        }
    }
}
