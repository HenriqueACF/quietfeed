package com.henriqueacf.quietfeed.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.henriqueacf.quietfeed.R
import com.henriqueacf.quietfeed.service.BlockingService
import com.henriqueacf.quietfeed.util.AccessibilityUtils

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val context = LocalContext.current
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
        Text(stringResource(R.string.onboarding_welcome), style = MaterialTheme.typography.headlineLarge)
        Text(
            stringResource(R.string.onboarding_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(4.dp))
        StepCard(
            number = "1",
            title = stringResource(R.string.label_accessibility),
            description = stringResource(R.string.onboarding_step1),
            done = serviceOn,
            actionLabel = R.string.open_accessibility,
            onAction = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
        )
        StepCard(
            number = "2",
            title = stringResource(R.string.label_battery),
            description = stringResource(R.string.onboarding_step2),
            done = batteryOk,
            actionLabel = R.string.disable_battery,
            onAction = { AccessibilityUtils.requestIgnoreBatteryOptimizations(context) },
        )

        Spacer(Modifier.height(4.dp))
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.finish))
        }
    }
}

@Composable
private fun StepCard(
    number: String,
    title: String,
    description: String,
    done: Boolean,
    actionLabel: Int,
    onAction: () -> Unit,
) {
    AppCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(number, style = MaterialTheme.typography.titleMedium)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusBadge(
                text = stringResource(if (done) R.string.status_done else R.string.status_pending),
                ok = done,
            )
        }
        if (!done) {
            Button(onClick = onAction, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(actionLabel))
            }
        }
    }
}
