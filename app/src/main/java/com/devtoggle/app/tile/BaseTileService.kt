package com.devtoggle.app.tile

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.devtoggle.app.Loc
import com.devtoggle.app.MainActivity
import com.devtoggle.app.R
import com.devtoggle.app.Toggles
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

abstract class BaseTileService : TileService() {
    protected abstract val iconRes: Int
    protected abstract val labelRes: Int
    protected open val supported: Boolean get() = true
    protected open val configured: Boolean get() = true

    protected abstract fun isOn(): Boolean
    protected abstract fun performToggle()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartListening() {
        super.onStartListening()
        refresh()
    }

    override fun onTileAdded() {
        super.onTileAdded()
        refresh()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onClick() {
        super.onClick()
        if (!supported) return
        if (!Toggles.canToggle(this) || !configured) {
            openApp()
            return
        }
        if (isLocked) unlockAndRun { runToggle() } else runToggle()
    }

    private fun runToggle() {
        scope.launch {
            performToggle()
            withContext(Dispatchers.Main) { refresh() }
        }
    }

    protected fun refresh() {
        val tile = qsTile ?: return
        val c = Loc.ctx(this)
        val baseLabel = c.getString(labelRes)
        tile.icon = Icon.createWithResource(this, iconRes)

        val (state, sub) = when {
            !supported -> Tile.STATE_UNAVAILABLE to c.getString(R.string.st_unavailable)
            !Toggles.canToggle(this) || !configured -> Tile.STATE_INACTIVE to c.getString(R.string.tile_set_up)
            isOn() -> Tile.STATE_ACTIVE to c.getString(R.string.st_on)
            else -> Tile.STATE_INACTIVE to c.getString(R.string.st_off)
        }

        tile.state = state
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.label = baseLabel
            tile.subtitle = sub
        } else {
            tile.label = "$baseLabel · $sub"
        }
        tile.contentDescription = "$baseLabel, $sub"
        tile.updateTile()
    }

    @Suppress("DEPRECATION", "StartActivityAndCollapseDeprecated")
    private fun openApp() {
        val i = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_IMMUTABLE))
        } else {
            startActivityAndCollapse(i)
        }
    }
}
