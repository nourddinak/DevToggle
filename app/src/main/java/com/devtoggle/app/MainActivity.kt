package com.devtoggle.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.devtoggle.app.ui.App
import com.devtoggle.app.ui.DevToggleTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Notices.createChannels(this)
        Updater.schedule(this)
        setContent { DevToggleTheme { App() } }
    }

    override fun onResume() {
        super.onResume()
        Toggles.syncSurfaces(this)
    }
}
