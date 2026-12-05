package com.devtoggle.app

import android.Manifest
import android.app.StatusBarManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.TileService
import androidx.core.content.ContextCompat
import com.devtoggle.app.core.DevSetting
import com.devtoggle.app.core.DevStates
import com.devtoggle.app.tile.DeveloperOptionsTileService
import com.devtoggle.app.tile.UsbDebuggingTileService
import com.devtoggle.app.tile.WirelessDebuggingTileService
import com.devtoggle.app.widget.DevToggleWidgetProvider

object Toggles {
    val wifiSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    fun adbCommand(ctx: Context) =
        "adb shell pm grant ${ctx.packageName} android.permission.WRITE_SECURE_SETTINGS"

    fun hasPermission(ctx: Context): Boolean =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun canToggle(ctx: Context): Boolean = hasPermission(ctx) || Shizuku.ready(ctx)

    /** Grants permanent WRITE_SECURE_SETTINGS automatically whenever Shizuku is ready. */
    fun ensurePermission(ctx: Context): Boolean {
        if (hasPermission(ctx)) return true
        if (Shizuku.ready(ctx)) Shizuku.grant(ctx.packageName)
        return hasPermission(ctx) || Shizuku.ready(ctx)
    }

    fun states(ctx: Context): DevStates = DevStates(
        dev = readGlobal(ctx, DevSetting.DEV_OPTIONS.key),
        usb = readGlobal(ctx, DevSetting.USB_DEBUGGING.key),
        wifi = wifiSupported && readGlobal(ctx, DevSetting.WIRELESS_DEBUGGING.key),
    )

    /** Sets only [setting] without altering any other setting. */
    fun set(ctx: Context, setting: DevSetting, enable: Boolean): Boolean {
        if (setting == DevSetting.WIRELESS_DEBUGGING && !wifiSupported) return false
        if (!ensurePermission(ctx)) return false
        val ok = writeGlobal(ctx, setting.key, if (enable) 1 else 0)
        syncSurfaces(ctx)
        return ok
    }

    fun toggle(ctx: Context, setting: DevSetting): Boolean =
        set(ctx, setting, !states(ctx)[setting])

    /** Refreshes all Quick Settings tiles and Home Screen widgets immediately. */
    fun syncSurfaces(ctx: Context) {
        val app = ctx.applicationContext
        listOf(
            DeveloperOptionsTileService::class.java,
            UsbDebuggingTileService::class.java,
            WirelessDebuggingTileService::class.java,
        ).forEach { cls ->
            runCatching { TileService.requestListeningState(app, ComponentName(app, cls)) }
        }
        runCatching { DevToggleWidgetProvider.updateAll(app) }
    }

    fun openDeveloperSettings(ctx: Context) {
        val primary = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val fallback = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { ctx.startActivity(primary) }.onFailure { runCatching { ctx.startActivity(fallback) } }
    }

    /** Android 13+ native one-tap Quick Settings tile placement dialog. Calls [onAdded] if placed or already active. */
    fun requestAddTile(ctx: Context, cls: Class<*>, label: String, iconRes: Int, onAdded: (Boolean) -> Unit = {}) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val sbm = ctx.getSystemService(StatusBarManager::class.java) ?: return
        runCatching {
            sbm.requestAddTileService(
                ComponentName(ctx, cls),
                label,
                Icon.createWithResource(ctx, iconRes),
                ctx.mainExecutor,
                { code ->
                    onAdded(
                        code == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ||
                            code == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
                    )
                },
            )
        }
    }

    fun hasWidget(ctx: Context): Boolean = runCatching {
        val mgr = AppWidgetManager.getInstance(ctx)
        mgr.getAppWidgetIds(ComponentName(ctx, DevToggleWidgetProvider::class.java)).isNotEmpty()
    }.getOrDefault(false)

    /** Native launcher prompt to pin the DevToggle widget onto the Home screen. */
    fun requestPinWidget(ctx: Context): Boolean {
        val mgr = AppWidgetManager.getInstance(ctx)
        if (!mgr.isRequestPinAppWidgetSupported) return false
        return runCatching {
            mgr.requestPinAppWidget(ComponentName(ctx, DevToggleWidgetProvider::class.java), null, null)
        }.getOrDefault(false)
    }

    private fun readGlobal(ctx: Context, key: String): Boolean =
        runCatching { Settings.Global.getInt(ctx.contentResolver, key, 0) == 1 }.getOrDefault(false)

    private fun writeGlobal(ctx: Context, key: String, value: Int): Boolean {
        val native = runCatching { Settings.Global.putInt(ctx.contentResolver, key, value) }.getOrDefault(false)
        if (native) return true
        return Shizuku.putGlobal(key, value)
    }
}
