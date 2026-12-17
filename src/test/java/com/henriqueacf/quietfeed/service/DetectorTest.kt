package com.henriqueacf.quietfeed.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectorTest {
    @Test
    fun `view ids de shorts batem`() {
        val ids = setOf(
            "com.google.android.youtube:id/foo",
            "com.google.android.youtube:id/reel_player_page_container",
        )
        assertTrue(Detector.matches(ids, Detector.SHORTS_IDS))
        assertFalse(Detector.matches(ids, Detector.REELS_IDS))
    }

    @Test
    fun `view ids de reels batem`() {
        val ids = setOf("com.instagram.android:id/clips_viewer_view_pager")
        assertTrue(Detector.matches(ids, Detector.REELS_IDS))
        assertFalse(Detector.matches(ids, Detector.SHORTS_IDS))
    }

    @Test
    fun `arvore vazia nao bate`() {
        assertFalse(Detector.matches(emptySet(), Detector.SHORTS_IDS))
        assertFalse(Detector.matches(emptySet(), Detector.REELS_IDS))
    }
}
