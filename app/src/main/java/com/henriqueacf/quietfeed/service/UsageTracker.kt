package com.henriqueacf.quietfeed.service

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import java.time.LocalDate
import java.time.ZoneId

internal data class ForegroundEvent(val timestamp: Long, val pkg: String, val resumed: Boolean)

internal fun foregroundMillis(events: List<ForegroundEvent>, pkg: String, now: Long): Long {
    var total = 0L
    var start: Long? = null
    for (e in events.sortedBy { it.timestamp }) {
        if (e.pkg != pkg) continue
        if (e.resumed) {
            if (start == null) start = e.timestamp
        } else {
            val s = start
            if (s != null) {
                total += (e.timestamp - s).coerceAtLeast(0)
                start = null
            }
        }
    }
    val s = start
    if (s != null) total += (now - s).coerceAtLeast(0)
    return total
}

class UsageTracker(context: Context) {
    private val appContext = context.applicationContext

    fun hasUsageAccess(): Boolean {
        val ops = appContext.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        return ops.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            appContext.packageName,
        ) == AppOpsManager.MODE_ALLOWED
    }

    fun instagramTodayMs(now: Long): Long {
        if (!hasUsageAccess()) return 0
        val dayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val usm = appContext.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val usageEvents = usm.queryEvents(dayStart, now) ?: return 0
        val events = ArrayList<ForegroundEvent>()
        val e = UsageEvents.Event()
        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(e)
            val pkg = e.packageName.orEmpty()
            when (e.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> events += ForegroundEvent(e.timeStamp, pkg, true)
                UsageEvents.Event.ACTIVITY_PAUSED -> events += ForegroundEvent(e.timeStamp, pkg, false)
            }
        }
        return foregroundMillis(events, BlockingService.PKG_INSTAGRAM, now)
    }
}
