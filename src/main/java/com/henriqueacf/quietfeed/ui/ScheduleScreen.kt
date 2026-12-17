package com.henriqueacf.quietfeed.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.henriqueacf.quietfeed.R
import com.henriqueacf.quietfeed.data.Prefs
import com.henriqueacf.quietfeed.data.PrefsRepository
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun ScheduleScreen(prefs: Prefs, repo: PrefsRepository, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHeader(stringResource(R.string.schedule_title), onBack = onBack)

        AppCard {
            SwitchRow(stringResource(R.string.schedule_enabled), prefs.scheduleEnabled) {
                scope.launch { repo.setScheduleEnabled(it) }
            }
        }

        AppCard {
            TimeRow(
                label = stringResource(R.string.schedule_start),
                minutes = prefs.scheduleStartMinutes,
            ) { scope.launch { repo.setScheduleStart(it) } }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            TimeRow(
                label = stringResource(R.string.schedule_end),
                minutes = prefs.scheduleEndMinutes,
            ) { scope.launch { repo.setScheduleEnd(it) } }
        }

        Text(
            stringResource(R.string.schedule_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@Composable
private fun TimeRow(label: String, minutes: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                String.format(Locale.getDefault(), "%02d:%02d", minutes / 60, minutes % 60),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onChange((minutes - 60 + 1440) % 1440) }) {
                Text(stringResource(R.string.hour_minus))
            }
            OutlinedButton(onClick = { onChange((minutes + 60) % 1440) }) {
                Text(stringResource(R.string.hour_plus))
            }
        }
    }
}
