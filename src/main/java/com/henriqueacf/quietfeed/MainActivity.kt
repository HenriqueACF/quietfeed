package com.henriqueacf.quietfeed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.henriqueacf.quietfeed.data.Prefs
import com.henriqueacf.quietfeed.data.PrefsRepository
import com.henriqueacf.quietfeed.data.StatsRepository
import com.henriqueacf.quietfeed.ui.LimitScreen
import com.henriqueacf.quietfeed.ui.LogScreen
import com.henriqueacf.quietfeed.ui.MainScreen
import com.henriqueacf.quietfeed.ui.OnboardingScreen
import com.henriqueacf.quietfeed.ui.QuietFeedTheme
import com.henriqueacf.quietfeed.ui.ScheduleScreen
import com.henriqueacf.quietfeed.ui.StatsScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = PrefsRepository(this)
        setContent {
            QuietFeedTheme {
                App(repo)
            }
        }
    }

    private enum class Screen { Main, Log, Stats, Schedule, Limit }

    @Composable
    private fun App(repo: PrefsRepository) {
        val statsRepo = remember { StatsRepository(this) }
        val prefs by repo.prefs.collectAsStateWithLifecycle<Prefs?>(initialValue = null)
        var screen by remember { mutableStateOf(Screen.Main) }
        val p = prefs ?: return

        when {
            !p.onboarded -> OnboardingScreen(
                onDone = { lifecycleScope.launch { repo.setOnboarded() } },
            )

            screen == Screen.Log -> LogScreen(onBack = { screen = Screen.Main })
            screen == Screen.Stats -> StatsScreen(statsRepo, onBack = { screen = Screen.Main })
            screen == Screen.Schedule -> ScheduleScreen(p, repo, onBack = { screen = Screen.Main })
            screen == Screen.Limit -> LimitScreen(p, repo, onBack = { screen = Screen.Main })

            else -> MainScreen(
                prefs = p,
                repo = repo,
                onOpenLog = { screen = Screen.Log },
                onOpenStats = { screen = Screen.Stats },
                onOpenSchedule = { screen = Screen.Schedule },
                onOpenLimit = { screen = Screen.Limit },
            )
        }
    }
}
