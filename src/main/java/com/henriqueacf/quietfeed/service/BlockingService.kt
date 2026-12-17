package com.henriqueacf.quietfeed.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.henriqueacf.quietfeed.data.BlockLog
import com.henriqueacf.quietfeed.data.Prefs
import com.henriqueacf.quietfeed.data.PrefsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class BlockingService : AccessibilityService() {
    private val cooldown = CooldownManager(COOLDOWN_MS)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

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

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != pkg) return

        val blocked = when (pkg) {
            PKG_YOUTUBE -> p.blockYoutube && Detector.isShorts(root)
            PKG_INSTAGRAM -> p.blockInstagram && Detector.isReels(root)
            else -> false
        }

        if (blocked) {
            cooldown.mark()
            BlockLog.record(pkg, System.currentTimeMillis())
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
    }
}
