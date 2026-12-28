package com.henriqueacf.quietfeed.util

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings

object AccessibilityUtils {
    fun isEnabled(context: Context, service: Class<*>): Boolean {
        val expected = ComponentName(context, service).flattenToString()
        val raw = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        return raw.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    internal fun updateServiceList(current: String?, component: String, enable: Boolean): String {
        val entries = current?.split(':')?.filter { it.isNotBlank() } ?: emptyList()
        val exists = entries.any { it.equals(component, ignoreCase = true) }
        return when {
            enable && exists -> entries.joinToString(":")
            enable -> (entries + component).joinToString(":")
            else -> entries.filterNot { it.equals(component, ignoreCase = true) }.joinToString(":")
        }
    }

    fun setEnabled(context: Context, service: Class<*>, enabled: Boolean): Boolean {
        val resolver = context.contentResolver
        val component = ComponentName(context, service).flattenToString()
        val current = Settings.Secure.getString(resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        return try {
            val ok = Settings.Secure.putString(
                resolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                updateServiceList(current, component, enabled),
            )
            if (ok && enabled) Settings.Secure.putInt(resolver, "accessibility_enabled", 1)
            ok
        } catch (e: SecurityException) {
            false
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun requestIgnoreBatteryOptimizations(context: Context) {
        val intent = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:${context.packageName}"),
        )
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }
}
