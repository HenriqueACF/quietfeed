package com.henriqueacf.quietfeed.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "prefs")

data class Prefs(
    val enabled: Boolean = false,
    val blockYoutube: Boolean = true,
    val blockInstagram: Boolean = true,
    val onboarded: Boolean = false,
    val scheduleEnabled: Boolean = false,
    val scheduleStartMinutes: Int = 22 * 60,
    val scheduleEndMinutes: Int = 6 * 60,
)

class PrefsRepository(context: Context) {
    private val ds = context.applicationContext.dataStore

    val prefs: Flow<Prefs> = ds.data.map { p ->
        Prefs(
            enabled = p[ENABLED] ?: true,
            blockYoutube = p[BLOCK_YOUTUBE] ?: true,
            blockInstagram = p[BLOCK_INSTAGRAM] ?: true,
            onboarded = p[ONBOARDED] ?: false,
            scheduleEnabled = p[SCHEDULE_ENABLED] ?: false,
            scheduleStartMinutes = p[SCHEDULE_START] ?: 22 * 60,
            scheduleEndMinutes = p[SCHEDULE_END] ?: 6 * 60,
        )
    }

    suspend fun setEnabled(v: Boolean) = ds.edit { it[ENABLED] = v }
    suspend fun setBlockYoutube(v: Boolean) = ds.edit { it[BLOCK_YOUTUBE] = v }
    suspend fun setBlockInstagram(v: Boolean) = ds.edit { it[BLOCK_INSTAGRAM] = v }
    suspend fun setOnboarded() = ds.edit { it[ONBOARDED] = true }
    suspend fun setScheduleEnabled(v: Boolean) = ds.edit { it[SCHEDULE_ENABLED] = v }
    suspend fun setScheduleStart(v: Int) = ds.edit { it[SCHEDULE_START] = v.mod(1440) }
    suspend fun setScheduleEnd(v: Int) = ds.edit { it[SCHEDULE_END] = v.mod(1440) }

    companion object {
        private val ENABLED = booleanPreferencesKey("enabled")
        private val BLOCK_YOUTUBE = booleanPreferencesKey("block_youtube")
        private val BLOCK_INSTAGRAM = booleanPreferencesKey("block_instagram")
        private val ONBOARDED = booleanPreferencesKey("onboarded")
        private val SCHEDULE_ENABLED = booleanPreferencesKey("schedule_enabled")
        private val SCHEDULE_START = intPreferencesKey("schedule_start")
        private val SCHEDULE_END = intPreferencesKey("schedule_end")
    }
}
