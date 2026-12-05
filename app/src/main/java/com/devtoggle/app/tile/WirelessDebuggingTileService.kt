package com.devtoggle.app.tile

import com.devtoggle.app.R
import com.devtoggle.app.Toggles
import com.devtoggle.app.core.DevSetting

class WirelessDebuggingTileService : BaseTileService() {
    override val iconRes = R.drawable.ic_wifi
    override val labelRes = R.string.tile_wifi
    override val supported get() = Toggles.wifiSupported
    override fun isOn() = Toggles.states(this).wifi
    override fun performToggle() { Toggles.toggle(this, DevSetting.WIRELESS_DEBUGGING) }
}
