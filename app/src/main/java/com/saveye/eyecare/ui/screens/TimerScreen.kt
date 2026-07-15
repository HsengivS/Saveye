package com.saveye.eyecare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.saveye.eyecare.service.UsageStatsPermission
import com.saveye.eyecare.ui.components.InfoCard
import com.saveye.eyecare.ui.viewmodel.TimerViewModel

@Composable
fun TimerScreen(viewModel: TimerViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current
    var hasUsageAccess by remember { mutableStateOf(viewModel.hasUsageAccess()) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasUsageAccess = viewModel.hasUsageAccess()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Saveye", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Every ${settings.workIntervalMinutes} min, look away for ${settings.breakDurationSeconds}s")
        Spacer(Modifier.height(24.dp))

        if (!hasUsageAccess) {
            InfoCard(
                title = "Usage access needed",
                body = "Saveye needs permission to see screen-on time so it can nudge you at the right moment.",
                action = {
                    Button(onClick = { context.startActivity(UsageStatsPermission.buildSettingsIntent()) }) {
                        Text("Open settings")
                    }
                }
            )
            Spacer(Modifier.height(24.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Background tracking")
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = settings.trackingEnabled,
                onCheckedChange = { enabled -> viewModel.setTrackingEnabled(enabled) },
                enabled = hasUsageAccess
            )
        }
    }
}
