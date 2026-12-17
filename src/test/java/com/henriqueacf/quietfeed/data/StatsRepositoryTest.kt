package com.henriqueacf.quietfeed.data

import org.junit.Assert.assertEquals
import org.junit.Test

class StatsRepositoryTest {
    @Test
    fun `days roundtrip`() {
        val days = mapOf(20000L to 3, 20005L to 7)
        assertEquals(days, decodeDays(encodeDays(days)))
    }

    @Test
    fun `decode ignores malformed entries`() {
        assertEquals(mapOf(20000L to 2), decodeDays("20000=2;bad;1=x;=4;5="))
        assertEquals(emptyMap<Long, Int>(), decodeDays(null))
        assertEquals(emptyMap<Long, Int>(), decodeDays(""))
    }
}
