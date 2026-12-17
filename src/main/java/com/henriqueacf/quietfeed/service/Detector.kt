package com.henriqueacf.quietfeed.service

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

object Detector {
    val SHORTS_IDS = listOf(
        "com.google.android.youtube:id/reel_player_page_container",
        "com.google.android.youtube:id/reel_watch_fragment_root",
    )

    val REELS_IDS = listOf(
        "com.instagram.android:id/clips_viewer_view_pager",
    )

    private const val MIN_WIDTH_RATIO = 0.5f
    private const val MIN_HEIGHT_RATIO = 0.35f

    fun isShorts(root: AccessibilityNodeInfo): Boolean = containsVisibleAny(root, SHORTS_IDS)

    fun isReels(root: AccessibilityNodeInfo): Boolean = containsVisibleAny(root, REELS_IDS)

    internal fun matches(ids: Collection<String>, targets: Collection<String>): Boolean =
        targets.any { it in ids }

    internal fun coversScreen(
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        screenWidth: Int,
        screenHeight: Int,
    ): Boolean {
        if (screenWidth <= 0 || screenHeight <= 0) return false
        val w = minOf(right, screenWidth) - maxOf(left, 0)
        val h = minOf(bottom, screenHeight) - maxOf(top, 0)
        return w >= screenWidth * MIN_WIDTH_RATIO && h >= screenHeight * MIN_HEIGHT_RATIO
    }

    private fun containsVisibleAny(root: AccessibilityNodeInfo, targets: List<String>): Boolean {
        val screen = Rect()
        root.getBoundsInScreen(screen)
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.addLast(root)
        while (stack.isNotEmpty()) {
            val node = stack.removeLast()
            val id = node.viewIdResourceName
            if (id != null && id in targets && node.isVisibleToUser) {
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                if (coversScreen(bounds.left, bounds.top, bounds.right, bounds.bottom, screen.width(), screen.height())) {
                    return true
                }
            }
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { stack.addLast(it) }
            }
        }
        return false
    }
}
