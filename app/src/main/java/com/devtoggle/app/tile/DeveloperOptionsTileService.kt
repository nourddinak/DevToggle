package com.devtoggle.app.tile

import com.devtoggle.app.R
import com.devtoggle.app.Toggles
import com.devtoggle.app.core.DevSetting

class DeveloperOptionsTileService : BaseTileService() {
    override val iconRes = R.drawable.ic_devtoggle
    override val labelRes = R.string.tile_dev_options
    override fun isOn() = Toggles.states(this).dev
    override fun performToggle() { Toggles.toggle(this, DevSetting.DEV_OPTIONS) }
}
