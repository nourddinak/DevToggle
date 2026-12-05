package com.devtoggle.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.devtoggle.app.MainActivity
import com.devtoggle.app.R
import com.devtoggle.app.Toggles
import com.devtoggle.app.core.DevSetting
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DevToggleWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateWidget(context, appWidgetManager, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val setting = when (intent.action) {
            ACTION_TOGGLE_DEV_OPTIONS -> DevSetting.DEV_OPTIONS
            ACTION_TOGGLE_USB_DEBUGGING -> DevSetting.USB_DEBUGGING
            ACTION_TOGGLE_WIRELESS_DEBUGGING -> DevSetting.WIRELESS_DEBUGGING
            else -> return
        }

        if (!Toggles.canToggle(context)) {
            runCatching {
                context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            return
        }

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Toggles.toggle(context, setting)
            } finally {
                updateAll(context)
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_DEV_OPTIONS = "com.devtoggle.app.widget.TOGGLE_DEV_OPTIONS"
        const val ACTION_TOGGLE_USB_DEBUGGING = "com.devtoggle.app.widget.TOGGLE_USB_DEBUGGING"
        const val ACTION_TOGGLE_WIRELESS_DEBUGGING = "com.devtoggle.app.widget.TOGGLE_WIRELESS_DEBUGGING"

        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, DevToggleWidgetProvider::class.java))
            for (id in ids) updateWidget(context, mgr, id)
        }

        private fun updateWidget(context: Context, mgr: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_devtoggle)
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

            fun broadcast(req: Int, action: String) = PendingIntent.getBroadcast(
                context,
                req,
                Intent(context, DevToggleWidgetProvider::class.java).setAction(action),
                flags,
            )

            views.setOnClickPendingIntent(R.id.btn_dev_options, broadcast(0, ACTION_TOGGLE_DEV_OPTIONS))
            views.setOnClickPendingIntent(R.id.btn_usb_debugging, broadcast(1, ACTION_TOGGLE_USB_DEBUGGING))
            views.setOnClickPendingIntent(R.id.btn_wireless_debugging, broadcast(2, ACTION_TOGGLE_WIRELESS_DEBUGGING))

            views.setViewVisibility(R.id.slot_wireless, if (Toggles.wifiSupported) View.VISIBLE else View.GONE)

            val states = if (Toggles.canToggle(context)) Toggles.states(context) else null
            fun bg(on: Boolean) = if (on) R.drawable.widget_button_bg_on_circle else R.drawable.widget_button_bg_circle

            views.setInt(R.id.btn_dev_options, "setBackgroundResource", bg(states?.dev == true))
            views.setInt(R.id.btn_usb_debugging, "setBackgroundResource", bg(states?.usb == true))
            views.setInt(R.id.btn_wireless_debugging, "setBackgroundResource", bg(states?.wifi == true))

            mgr.updateAppWidget(id, views)
        }
    }
}
