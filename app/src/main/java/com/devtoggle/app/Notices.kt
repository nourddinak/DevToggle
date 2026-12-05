package com.devtoggle.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object Notices {
    private const val UPDATE_ID = 1
    private const val UPDATES = "dt2_updates"

    private fun nm(ctx: Context) = ctx.getSystemService(NotificationManager::class.java)

    fun createChannels(ctx: Context) {
        nm(ctx).createNotificationChannel(
            NotificationChannel(UPDATES, Loc.ctx(ctx).getString(R.string.ch_updates), NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    fun update(ctx: Context, version: String) {
        if (!nm(ctx).areNotificationsEnabled()) return
        val open = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val title = Loc.ctx(ctx).getString(R.string.n_update_title, version)
        val text = Loc.ctx(ctx).getString(R.string.n_update_text)
        val n = Notification.Builder(ctx, UPDATES)
            .setSmallIcon(R.drawable.ic_devtoggle)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .build()
        nm(ctx).notify(UPDATE_ID, n)
    }
}
