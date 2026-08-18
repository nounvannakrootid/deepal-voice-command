package kh.com.deepal.cambodia.vannak.voicecommands.widget

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import kh.com.deepal.cambodia.vannak.voicecommands.R

/**
 * Quick Settings tile ("Control Panel"): appears in the system Quick
 * Settings shade once the user adds it via the pencil/edit icon there.
 * Most devices also surface Quick Settings from the lock screen (device
 * setting: "show quick settings on lock screen"), which is the closest
 * thing to a lock-screen control that third-party apps can hook into —
 * Android hasn't allowed custom lock-screen widgets since Android 5.0.
 *
 * Tapping the tile speaks the wake-up phrase via SpeakService.
 */
class DeepalQuickSettingsTile : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            label = getString(R.string.tile_label)
            state = Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()

        val intent = Intent(this, SpeakService::class.java).apply {
            putExtra(SpeakService.EXTRA_TEXT, "你好深蓝")
        }
        startService(intent)

        qsTile?.apply {
            state = Tile.STATE_ACTIVE
            updateTile()
        }
    }
}
