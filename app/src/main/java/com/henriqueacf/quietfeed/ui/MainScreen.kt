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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
fun MainScreen(
    prefs: Prefs,
    repo: PrefsRepository,
    onOpenLog: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenLimit: () -> Unit,
) {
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
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge)

        MasterCard(prefs.enabled) { scope.launch { repo.setEnabled(it) } }

        SectionLabel(stringResource(R.string.section_blocking))
        AppCard {
            SwitchRow(stringResource(R.string.block_youtube), prefs.blockYoutube) {
                scope.launch { repo.setBlockYoutube(it) }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SwitchRow(stringResource(R.string.block_instagram), prefs.blockInstagram) {
                scope.launch { repo.setBlockInstagram(it) }
            }
        }

        SectionLabel(stringResource(R.string.section_status))
        AppCard {
            StatusLine(
                label = stringResource(R.string.label_accessibility),
                ok = serviceOn,
                actionLabel = R.string.open_accessibility,
                onAction = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            StatusLine(
                label = stringResource(R.string.label_battery),
                ok = batteryOk,
                actionLabel = R.string.disable_battery,
                onAction = { AccessibilityUtils.requestIgnoreBatteryOptimizations(context) },
            )
        }

        SectionLabel(stringResource(R.string.section_more))
        AppCard {
            NavRow(stringResource(R.string.main_schedule), onOpenSchedule)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            NavRow(stringResource(R.string.main_limit), onOpenLimit)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            NavRow(stringResource(R.string.main_stats), onOpenStats)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            NavRow(stringResource(R.string.view_log), onOpenLog)
        }
    }
}

@Composable
private fun MasterCard(enabled: Boolean, onChange: (Boolean) -> Unit) {
    val container = if (enabled) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val content = if (enabled) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.master_title), style = MaterialTheme.typography.headlineSmall)
                Text(
                    stringResource(if (enabled) R.string.status_on else R.string.status_off),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Switch(checked = enabled, onCheckedChange = onChange)
        }
    }
}

@Composable
private fun StatusLine(label: String, ok: Boolean, actionLabel: Int, onAction: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            StatusBadge(
                text = stringResource(if (ok) R.string.status_on else R.string.status_off),
                ok = ok,
            )
        }
        if (!ok) {
            Button(onClick = onAction) {
                Text(stringResource(actionLabel))
            }
        }
    }
}
