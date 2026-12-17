package com.henriqueacf.quietfeed.service

import com.henriqueacf.quietfeed.data.Schedule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleTest {
    @Test
    fun `dentro da janela`() {
        assertTrue(Schedule.isActive(10 * 60, 8 * 60, 12 * 60))
    }

    @Test
    fun `fora da janela antes e depois`() {
        assertFalse(Schedule.isActive(7 * 60, 8 * 60, 12 * 60))
        assertFalse(Schedule.isActive(13 * 60, 8 * 60, 12 * 60))
    }

    @Test
    fun `inicio incluido fim excluido`() {
        assertTrue(Schedule.isActive(8 * 60, 8 * 60, 12 * 60))
        assertFalse(Schedule.isActive(12 * 60, 8 * 60, 12 * 60))
    }

    @Test
    fun `janela que cruza meia-noite`() {
        assertTrue(Schedule.isActive(23 * 60, 22 * 60, 6 * 60))
        assertTrue(Schedule.isActive(2 * 60, 22 * 60, 6 * 60))
        assertFalse(Schedule.isActive(12 * 60, 22 * 60, 6 * 60))
        assertFalse(Schedule.isActive(6 * 60, 22 * 60, 6 * 60))
        assertFalse(Schedule.isActive(21 * 60, 22 * 60, 6 * 60))
    }

    @Test
    fun `inicio igual fim ativo o dia todo`() {
        assertTrue(Schedule.isActive(0, 8 * 60, 8 * 60))
        assertTrue(Schedule.isActive(12 * 60, 8 * 60, 8 * 60))
        assertTrue(Schedule.isActive(1439, 8 * 60, 8 * 60))
    }
}
