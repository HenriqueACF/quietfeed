package com.henriqueacf.quietfeed.service

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.henriqueacf.quietfeed.R
import com.henriqueacf.quietfeed.util.AccessibilityUtils

class QuietFeedTileService : TileService() {
    override fun onStartListening() {
        updateTile()
    }

    override fun onTileAdded() {
        updateTile()
    }

    override fun onClick() {
        val enabled = AccessibilityUtils.isEnabled(this, BlockingService::class.java)
        if (AccessibilityUtils.setEnabled(this, BlockingService::class.java, !enabled)) {
            updateTile()
        } else {
            openAccessibilitySettings()
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val enabled = AccessibilityUtils.isEnabled(this, BlockingService::class.java)
        tile.state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_label)
        tile.contentDescription = getString(if (enabled) R.string.status_on else R.string.status_off)
        tile.icon = Icon.createWithResource(this, R.drawable.ic_tile)
        tile.updateTile()
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        unlockAndRun {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pendingIntent = PendingIntent.getActivity(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE,
                )
                startActivityAndCollapse(pendingIntent)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
        }
    }
}
