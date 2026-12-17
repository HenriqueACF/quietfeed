package com.henriqueacf.quietfeed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.henriqueacf.quietfeed.data.Prefs
import com.henriqueacf.quietfeed.data.PrefsRepository
import com.henriqueacf.quietfeed.ui.LogScreen
import com.henriqueacf.quietfeed.ui.MainScreen
import com.henriqueacf.quietfeed.ui.OnboardingScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = PrefsRepository(this)
        setContent {
            MaterialTheme {
                App(repo)
            }
        }
    }

    @Composable
    private fun App(repo: PrefsRepository) {
        val prefs by repo.prefs.collectAsStateWithLifecycle<Prefs?>(initialValue = null)
        var showLog by remember { mutableStateOf(false) }
        val p = prefs ?: return

        when {
            showLog -> LogScreen(onBack = { showLog = false })

            !p.onboarded -> OnboardingScreen(
                onDone = { lifecycleScope.launch { repo.setOnboarded() } },
            )

            else -> MainScreen(
                prefs = p,
                repo = repo,
                onOpenLog = { showLog = true },
            )
        }
    }
}
