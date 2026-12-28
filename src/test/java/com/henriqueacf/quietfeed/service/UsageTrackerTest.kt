package com.henriqueacf.quietfeed.service

import org.junit.Assert.assertEquals
import org.junit.Test

class UsageTrackerTest {
    private val pkg = "com.instagram.android"
    private val other = "com.other.app"

    private fun resume(ts: Long, p: String = pkg) = ForegroundEvent(ts, p, true)
    private fun pause(ts: Long, p: String = pkg) = ForegroundEvent(ts, p, false)

    @Test
    fun `varias sessoes completas`() {
        val events = listOf(
            resume(1_000),
            pause(5_000),
            resume(10_000),
            pause(12_000),
        )
        assertEquals(6_000L, foregroundMillis(events, pkg, now = 20_000))
    }

    @Test
    fun `sessao ainda aberta no now`() {
        val events = listOf(
            resume(1_000),
            pause(4_000),
            resume(10_000),
        )
        assertEquals(8_000L, foregroundMillis(events, pkg, now = 15_000))
    }

    @Test
    fun `outros pacotes ignorados`() {
        val events = listOf(
            resume(1_000, other),
            pause(9_000, other),
            resume(2_000),
            pause(5_000),
        )
        assertEquals(3_000L, foregroundMillis(events, pkg, now = 20_000))
    }

    @Test
    fun `pause sem resume anterior e ignorado`() {
        val events = listOf(
            pause(1_000),
            resume(2_000),
            pause(5_000),
        )
        assertEquals(3_000L, foregroundMillis(events, pkg, now = 20_000))
    }

    @Test
    fun `lista vazia`() {
        assertEquals(0L, foregroundMillis(emptyList(), pkg, now = 20_000))
    }
}
