package com.henriqueacf.quietfeed.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
        modifier = Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.onboarding_title), style = MaterialTheme.typography.headlineMedium)

        Text(stringResource(R.string.onboarding_step1))
        Button(onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) {
            Text(stringResource(R.string.open_accessibility))
        }
        Text(stringResource(if (serviceOn) R.string.status_done else R.string.status_pending))

        Text(stringResource(R.string.onboarding_step2))
        if (!batteryOk) {
            Button(onClick = { AccessibilityUtils.requestIgnoreBatteryOptimizations(context) }) {
                Text(stringResource(R.string.disable_battery))
            }
        }
        Text(stringResource(if (batteryOk) R.string.status_done else R.string.status_pending))

        Spacer(Modifier.height(12.dp))
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.finish))
        }
    }
}
