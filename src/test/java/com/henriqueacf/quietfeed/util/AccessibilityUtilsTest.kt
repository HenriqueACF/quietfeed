package com.henriqueacf.quietfeed.util

import org.junit.Assert.assertEquals
import org.junit.Test

class AccessibilityUtilsTest {
    private val self = "com.henriqueacf.quietfeed/com.henriqueacf.quietfeed.service.BlockingService"
    private val other = "com.outro.app/com.outro.app.Service"

    @Test
    fun `adiciona em lista vazia ou nula`() {
        assertEquals(self, AccessibilityUtils.updateServiceList(null, self, true))
        assertEquals(self, AccessibilityUtils.updateServiceList("", self, true))
        assertEquals(self, AccessibilityUtils.updateServiceList("  ", self, true))
        assertEquals(self, AccessibilityUtils.updateServiceList(":", self, true))
    }

    @Test
    fun `adiciona preservando outros servicos`() {
        assertEquals("$other:$self", AccessibilityUtils.updateServiceList(other, self, true))
        assertEquals("$other:$self", AccessibilityUtils.updateServiceList("$other::", self, true))
    }

    @Test
    fun `adicionar duplicado nao altera`() {
        assertEquals("$other:$self", AccessibilityUtils.updateServiceList("$other:$self", self, true))
        assertEquals(self.uppercase(), AccessibilityUtils.updateServiceList(self.uppercase(), self.lowercase(), true))
    }

    @Test
    fun `remove mantendo outros servicos`() {
        assertEquals(other, AccessibilityUtils.updateServiceList("$self:$other", self, false))
        assertEquals(other, AccessibilityUtils.updateServiceList("$other:$self", self, false))
        assertEquals(other, AccessibilityUtils.updateServiceList(other, self, false))
    }

    @Test
    fun `remover o ultimo retorna vazio`() {
        assertEquals("", AccessibilityUtils.updateServiceList(self, self, false))
        assertEquals("", AccessibilityUtils.updateServiceList(self.uppercase(), self, false))
        assertEquals("", AccessibilityUtils.updateServiceList(null, self, false))
        assertEquals("", AccessibilityUtils.updateServiceList("::", self, false))
    }
}
