package com.henriqueacf.quietfeed.ui

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.henriqueacf.quietfeed.service.UsageTracker
import kotlinx.coroutines.launch

@Composable
fun LimitScreen(prefs: Prefs, repo: PrefsRepository, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var usageOk by remember { mutableStateOf(UsageTracker(context).hasUsageAccess()) }

    LifecycleResumeEffect(Unit) {
        usageOk = UsageTracker(context).hasUsageAccess()
        onPauseOrDispose {}
    }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHeader(stringResource(R.string.limit_title), onBack = onBack)

        AppCard {
            SwitchRow(stringResource(R.string.limit_enabled), prefs.dailyLimitEnabled) {
                scope.launch { repo.setDailyLimitEnabled(it) }
            }
        }

        AppCard {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        stringResource(R.string.limit_minutes_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(R.string.limit_minutes_value, prefs.instagramLimitMinutes),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        scope.launch { repo.setInstagramLimitMinutes(prefs.instagramLimitMinutes - 15) }
                    }) {
                        Text(stringResource(R.string.limit_minus))
                    }
                    OutlinedButton(onClick = {
                        scope.launch { repo.setInstagramLimitMinutes(prefs.instagramLimitMinutes + 15) }
                    }) {
                        Text(stringResource(R.string.limit_plus))
                    }
                }
            }
        }

        AppCard {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        stringResource(R.string.label_usage_access),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    StatusBadge(
                        text = stringResource(if (usageOk) R.string.status_on else R.string.status_off),
                        ok = usageOk,
                    )
                }
                if (!usageOk) {
                    Button(onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }) {
                        Text(stringResource(R.string.limit_grant_permission))
                    }
                }
            }
        }

        Text(
            stringResource(R.string.limit_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}
