package com.henriqueacf.quietfeed.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "prefs")

data class Prefs(
    val enabled: Boolean = false,
    val blockYoutube: Boolean = true,
    val blockInstagram: Boolean = true,
    val onboarded: Boolean = false,
)

class PrefsRepository(context: Context) {
    private val ds = context.applicationContext.dataStore

    val prefs: Flow<Prefs> = ds.data.map { p ->
        Prefs(
            enabled = p[ENABLED] ?: true,
            blockYoutube = p[BLOCK_YOUTUBE] ?: true,
            blockInstagram = p[BLOCK_INSTAGRAM] ?: true,
            onboarded = p[ONBOARDED] ?: false,
        )
    }

    suspend fun setEnabled(v: Boolean) = ds.edit { it[ENABLED] = v }
    suspend fun setBlockYoutube(v: Boolean) = ds.edit { it[BLOCK_YOUTUBE] = v }
    suspend fun setBlockInstagram(v: Boolean) = ds.edit { it[BLOCK_INSTAGRAM] = v }
    suspend fun setOnboarded() = ds.edit { it[ONBOARDED] = true }

    companion object {
        private val ENABLED = booleanPreferencesKey("enabled")
        private val BLOCK_YOUTUBE = booleanPreferencesKey("block_youtube")
        private val BLOCK_INSTAGRAM = booleanPreferencesKey("block_instagram")
        private val ONBOARDED = booleanPreferencesKey("onboarded")
    }
}
