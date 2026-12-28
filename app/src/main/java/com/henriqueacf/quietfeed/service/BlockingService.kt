package com.henriqueacf.quietfeed.service

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import com.henriqueacf.quietfeed.data.BlockLog
import com.henriqueacf.quietfeed.data.Prefs
import com.henriqueacf.quietfeed.data.PrefsRepository
import com.henriqueacf.quietfeed.data.Schedule
import com.henriqueacf.quietfeed.data.StatsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.time.LocalTime

class BlockingService : AccessibilityService() {
    private val cooldown = CooldownManager(COOLDOWN_MS)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val stats by lazy { StatsRepository(this) }
    private val usage by lazy { UsageTracker(this) }
    private var lastLimitCheckUptime = 0L

    @Volatile
    private var prefs = Prefs()

    override fun onServiceConnected() {
        val repo = PrefsRepository(this)
        scope.launch { repo.prefs.collect { prefs = it } }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val pkg = event.packageName?.toString() ?: return
        if (pkg != PKG_YOUTUBE && pkg != PKG_INSTAGRAM) return

        val p = prefs
        if (!p.enabled || !cooldown.ready()) return
        if (pkg == PKG_INSTAGRAM && p.dailyLimitEnabled) {
            val uptime = SystemClock.uptimeMillis()
            if (uptime - lastLimitCheckUptime >= LIMIT_CHECK_MS) {
                lastLimitCheckUptime = uptime
                val ts = System.currentTimeMillis()
                if (usage.hasUsageAccess() &&
                    usage.instagramTodayMs(ts) >= p.instagramLimitMinutes * 60_000L
                ) {
                    cooldown.mark()
                    BlockLog.record(pkg, ts)
                    scope.launch { stats.recordBlock(pkg, ts) }
                    performGlobalAction(GLOBAL_ACTION_HOME)
                    return
                }
            }
        }
        if (p.scheduleEnabled) {
            val now = LocalTime.now()
            if (!Schedule.isActive(now.hour * 60 + now.minute, p.scheduleStartMinutes, p.scheduleEndMinutes)) return
        }

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != pkg) return

        val blocked = when (pkg) {
            PKG_YOUTUBE -> p.blockYoutube && Detector.isShorts(root)
            PKG_INSTAGRAM -> p.blockInstagram && Detector.isReels(root)
            else -> false
        }

        if (blocked) {
            cooldown.mark()
            val ts = System.currentTimeMillis()
            BlockLog.record(pkg, ts)
            scope.launch { stats.recordBlock(pkg, ts) }
            performGlobalAction(GLOBAL_ACTION_BACK)
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val PKG_YOUTUBE = "com.google.android.youtube"
        const val PKG_INSTAGRAM = "com.instagram.android"
        const val COOLDOWN_MS = 1500L
        const val LIMIT_CHECK_MS = 2000L
    }
}
