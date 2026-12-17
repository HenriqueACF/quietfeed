package com.henriqueacf.quietfeed.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

object BlockLog {
    data class Entry(val packageName: String, val timestamp: Long)

    private const val MAX = 20

    private val _entries = MutableStateFlow<List<Entry>>(emptyList())
    val entries: StateFlow<List<Entry>> = _entries

    fun record(packageName: String, timestamp: Long) {
        _entries.update { (listOf(Entry(packageName, timestamp)) + it).take(MAX) }
    }
}
