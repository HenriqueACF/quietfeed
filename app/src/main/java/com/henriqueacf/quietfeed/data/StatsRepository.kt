package com.henriqueacf.quietfeed.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private val Context.statsDataStore by preferencesDataStore(name = "stats")

private const val YOUTUBE = "com.google.android.youtube"
private const val INSTAGRAM = "com.instagram.android"
private const val RETAIN_DAYS = 7L

data class Stats(
    val youtubeTotal: Int,
    val instagramTotal: Int,
    val youtubeToday: Int,
    val instagramToday: Int,
)

internal fun encodeDays(days: Map<Long, Int>): String =
    days.entries.joinToString(";") { "${it.key}=${it.value}" }

internal fun decodeDays(raw: String?): Map<Long, Int> =
    raw?.split(';').orEmpty().mapNotNull { entry ->
        val parts = entry.split('=')
        if (parts.size != 2) return@mapNotNull null
        val day = parts[0].toLongOrNull() ?: return@mapNotNull null
        val count = parts[1].toIntOrNull() ?: return@mapNotNull null
        day to count
    }.toMap()

class StatsRepository(context: Context) {
    private val ds = context.applicationContext.statsDataStore

    val stats: Flow<Stats> = ds.data.map { p ->
        val today = LocalDate.now().toEpochDay()
        Stats(
            youtubeTotal = p[YOUTUBE_TOTAL] ?: 0,
            instagramTotal = p[INSTAGRAM_TOTAL] ?: 0,
            youtubeToday = decodeDays(p[YOUTUBE_DAYS])[today] ?: 0,
            instagramToday = decodeDays(p[INSTAGRAM_DAYS])[today] ?: 0,
        )
    }

    suspend fun recordBlock(packageName: String, timestamp: Long) {
        val prefix = when (packageName) {
            YOUTUBE -> "youtube"
            INSTAGRAM -> "instagram"
            else -> return
        }
        val totalKey = intPreferencesKey("${prefix}_total")
        val daysKey = stringPreferencesKey("${prefix}_days")
        val day = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

        ds.edit { p ->
            p[totalKey] = (p[totalKey] ?: 0) + 1
            val today = LocalDate.now().toEpochDay()
            val days = decodeDays(p[daysKey]).toMutableMap()
            days[day] = (days[day] ?: 0) + 1
            days.keys.retainAll { it > today - RETAIN_DAYS }
            p[daysKey] = encodeDays(days)
        }
    }

    companion object {
        private val YOUTUBE_TOTAL = intPreferencesKey("youtube_total")
        private val INSTAGRAM_TOTAL = intPreferencesKey("instagram_total")
        private val YOUTUBE_DAYS = stringPreferencesKey("youtube_days")
        private val INSTAGRAM_DAYS = stringPreferencesKey("instagram_days")
    }
}
