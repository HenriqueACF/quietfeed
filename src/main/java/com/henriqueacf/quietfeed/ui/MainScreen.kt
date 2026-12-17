package com.henriqueacf.quietfeed.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.henriqueacf.quietfeed.R
import com.henriqueacf.quietfeed.data.Prefs
import com.henriqueacf.quietfeed.data.PrefsRepository
import com.henriqueacf.quietfeed.service.BlockingService
import com.henriqueacf.quietfeed.util.AccessibilityUtils
import kotlinx.coroutines.launch

@Composable
fun MainScreen(prefs: Prefs, repo: PrefsRepository, onOpenLog: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var serviceOn by remember {
        mutableStateOf(AccessibilityUtils.isEnabled(context, BlockingService::class.java))
    }
    var batteryOk by remember {
        mutableStateOf(AccessibilityUtils.isIgnoringBatteryOptimizations(context))
    }

    LifecycleResumeEffect(Unit) {
        serviceOn = AccessibilityUtils.isEnabled(context, BlockingService::class.java)
        batteryOk = AccessibilityUtils.isIgnoringBatteryOptimizations(context)
        onPauseOrDispose {}
    }

    Column(
        modifier = Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)

        Text(stringResource(if (serviceOn) R.string.service_on else R.string.service_off))
        Button(onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) {
            Text(stringResource(R.string.open_accessibility))
        }

        Text(stringResource(if (batteryOk) R.string.battery_ok else R.string.battery_bad))
        if (!batteryOk) {
            Button(onClick = { AccessibilityUtils.requestIgnoreBatteryOptimizations(context) }) {
                Text(stringResource(R.string.disable_battery))
            }
        }

        HorizontalDivider()

        ToggleRow(stringResource(R.string.blocking_enabled), prefs.enabled) {
            scope.launch { repo.setEnabled(it) }
        }
        ToggleRow(stringResource(R.string.block_youtube), prefs.blockYoutube) {
            scope.launch { repo.setBlockYoutube(it) }
        }
        ToggleRow(stringResource(R.string.block_instagram), prefs.blockInstagram) {
            scope.launch { repo.setBlockInstagram(it) }
        }

        OutlinedButton(onClick = onOpenLog) {
            Text(stringResource(R.string.view_log))
        }
    }
}

@Composable
internal fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
