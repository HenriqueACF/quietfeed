package com.henriqueacf.quietfeed.service

import android.view.accessibility.AccessibilityNodeInfo

object Detector {
    val SHORTS_IDS = listOf(
        "com.google.android.youtube:id/reel_player_page_container",
        "com.google.android.youtube:id/reel_watch_fragment_root",
    )

    val REELS_IDS = listOf(
        "com.instagram.android:id/clips_viewer_view_pager",
    )

    fun isShorts(root: AccessibilityNodeInfo): Boolean = containsAny(root, SHORTS_IDS)

    fun isReels(root: AccessibilityNodeInfo): Boolean = containsAny(root, REELS_IDS)

    internal fun matches(ids: Collection<String>, targets: Collection<String>): Boolean =
        targets.any { it in ids }

    private fun containsAny(root: AccessibilityNodeInfo, targets: List<String>): Boolean {
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.addLast(root)
        while (stack.isNotEmpty()) {
            val node = stack.removeLast()
            if (node.viewIdResourceName?.let { it in targets } == true) return true
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { stack.addLast(it) }
            }
        }
        return false
    }
}
