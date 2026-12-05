package com.devtoggle.app.tile

import com.devtoggle.app.R
import com.devtoggle.app.Toggles
import com.devtoggle.app.core.DevSetting

class UsbDebuggingTileService : BaseTileService() {
    override val iconRes = R.drawable.ic_usb
    override val labelRes = R.string.tile_usb
    override fun isOn() = Toggles.states(this).usb
    override fun performToggle() { Toggles.toggle(this, DevSetting.USB_DEBUGGING) }
}
