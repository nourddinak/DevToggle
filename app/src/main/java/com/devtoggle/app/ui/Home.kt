package com.devtoggle.app.ui

import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CodeOff
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devtoggle.app.R
import com.devtoggle.app.Shizuku
import com.devtoggle.app.Toggles
import com.devtoggle.app.core.DevSetting
import com.devtoggle.app.core.DevStates
import com.devtoggle.app.core.issues
import com.devtoggle.app.tile.DeveloperOptionsTileService
import com.devtoggle.app.tile.UsbDebuggingTileService
import com.devtoggle.app.tile.WirelessDebuggingTileService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun Home(nav: Nav) {
    val ctx = LocalContext.current
    val tick = ticker()
    val scope = rememberCoroutineScope()

    var states by remember { mutableStateOf(Toggles.states(ctx)) }
    var hasPerm by remember { mutableStateOf(Toggles.hasPermission(ctx)) }
    var shizukuReady by remember { mutableStateOf(Shizuku.ready(ctx)) }
    var widgetAdded by remember { mutableStateOf(Toggles.hasWidget(ctx)) }
    var showTilesSheet by remember { mutableStateOf(false) }

    LaunchedEffect(tick) {
        states = Toggles.states(ctx)
        hasPerm = Toggles.hasPermission(ctx)
        shizukuReady = Shizuku.ready(ctx)
        widgetAdded = Toggles.hasWidget(ctx)
    }

    DisposableEffect(Unit) {
        val l = Shizuku.observe {
            hasPerm = Toggles.hasPermission(ctx)
            shizukuReady = Shizuku.ready(ctx)
        }
        onDispose { Shizuku.remove(l) }
    }

    LaunchedEffect(shizukuReady) {
        if (!hasPerm && shizukuReady) {
            withContext(Dispatchers.IO) { Toggles.ensurePermission(ctx) }
            hasPerm = Toggles.hasPermission(ctx)
            Toggles.syncSurfaces(ctx)
        }
    }

    val canToggle = hasPerm || shizukuReady
    val problemList = issues(canToggle)

    fun flip(setting: DevSetting, on: Boolean) {
        if (!canToggle) {
            nav.go(Route.FIX)
            return
        }
        scope.launch {
            withContext(Dispatchers.IO) { Toggles.set(ctx, setting, on) }
            states = Toggles.states(ctx)
            hasPerm = Toggles.hasPermission(ctx)
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Header("DevToggle", onBack = null) {
            LanguageButton()
            IconButton(onClick = { nav.go(Route.FIX) }) {
                BadgedBox(badge = { if (problemList.isNotEmpty()) androidx.compose.material3.Badge { Text("${problemList.size}") } }) {
                    Icon(Icons.Rounded.Build, stringResource(R.string.fix_it))
                }
            }
            IconButton(onClick = { nav.go(Route.SETTINGS) }) {
                Icon(Icons.Rounded.Settings, stringResource(R.string.settings))
            }
        }

        Gap(6.dp)
        Hero(states, canToggle)
        Gap(18.dp)
        PowerButton(on = states.dev) { flip(DevSetting.DEV_OPTIONS, !states.dev) }

        if (problemList.isNotEmpty()) {
            Gap(14.dp)
            Panel(onClick = { nav.go(Route.FIX) }, color = tones.warn.copy(alpha = 0.12f)) {
                Row2(
                    Icons.Rounded.Warning,
                    stringResource(R.string.perm_needed),
                    stringResource(R.string.tap_to_fix),
                    tint = tones.warn,
                ) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) }
            }
        }

        Gap(18.dp)
        Panel {
            SwitchRow(
                Icons.Rounded.DeveloperMode,
                stringResource(R.string.tile_dev_options),
                null,
                states.dev,
                tint = if (states.dev) tones.good else MaterialTheme.colorScheme.onSurfaceVariant,
            ) { on -> flip(DevSetting.DEV_OPTIONS, on) }
            SwitchRow(
                Icons.Rounded.Usb,
                stringResource(R.string.tile_usb),
                null,
                states.usb,
                tint = if (states.usb) tones.good else MaterialTheme.colorScheme.onSurfaceVariant,
            ) { on -> flip(DevSetting.USB_DEBUGGING, on) }
            if (Toggles.wifiSupported) {
                SwitchRow(
                    Icons.Rounded.Wifi,
                    stringResource(R.string.tile_wifi),
                    null,
                    states.wifi,
                    tint = if (states.wifi) tones.good else MaterialTheme.colorScheme.onSurfaceVariant,
                ) { on -> flip(DevSetting.WIRELESS_DEBUGGING, on) }
            }
        }

        Gap(12.dp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ShortcutCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.DashboardCustomize,
                label = stringResource(R.string.quick_tiles),
                done = false,
                onClick = { showTilesSheet = true },
            )
            ShortcutCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Widgets,
                label = stringResource(R.string.widget),
                done = widgetAdded,
                onClick = {
                    if (!Toggles.requestPinWidget(ctx)) {
                        Toast.makeText(ctx, R.string.st_unavailable, Toast.LENGTH_SHORT).show()
                    }
                },
            )
        }

        Gap(12.dp)
        OutlinedButton(
            onClick = { Toggles.openDeveloperSettings(ctx) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            shape = RoundedCornerShape(20.dp),
        ) {
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.open_dev_options))
        }
        Gap(24.dp)
    }

    if (showTilesSheet) {
        TilesSheet(onDismiss = { showTilesSheet = false })
    }
}

@Composable
private fun ShortcutCard(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    done: Boolean,
    onClick: () -> Unit,
) {
    Panel(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Badge(icon, tint = if (done) tones.good else MaterialTheme.colorScheme.primary, size = 38.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                label,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (done) {
                Icon(Icons.Rounded.CheckCircle, null, tint = tones.good, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TilesSheet(onDismiss: () -> Unit) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Badge(Icons.Rounded.DashboardCustomize, size = 44.dp)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.qs_tiles), style = MaterialTheme.typography.headlineSmall)
            }
            TilesAdderPanel()
        }
    }
}

@Composable
fun TilesAdderPanel() {
    val ctx = LocalContext.current
    val canRequest = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val added = remember { mutableStateMapOf<String, Boolean>() }

    val devLabel = stringResource(R.string.tile_dev_options)
    val usbLabel = stringResource(R.string.tile_usb)
    val shadeHint = if (canRequest) null else stringResource(R.string.shade_edit_hint)

    Panel {
        TileAddRow(Icons.Rounded.DeveloperMode, devLabel, shadeHint, canRequest, added["dev"] == true) {
            Toggles.requestAddTile(ctx, DeveloperOptionsTileService::class.java, devLabel, R.drawable.ic_devtoggle) { ok ->
                if (ok) added["dev"] = true
            }
        }
        TileAddRow(Icons.Rounded.Usb, usbLabel, null, canRequest, added["usb"] == true) {
            Toggles.requestAddTile(ctx, UsbDebuggingTileService::class.java, usbLabel, R.drawable.ic_usb) { ok ->
                if (ok) added["usb"] = true
            }
        }
        if (Toggles.wifiSupported) {
            val wifiLabel = stringResource(R.string.tile_wifi)
            TileAddRow(Icons.Rounded.Wifi, wifiLabel, null, canRequest, added["wifi"] == true) {
                Toggles.requestAddTile(ctx, WirelessDebuggingTileService::class.java, wifiLabel, R.drawable.ic_wifi) { ok ->
                    if (ok) added["wifi"] = true
                }
            }
        }
    }
}

@Composable
private fun TileAddRow(
    icon: ImageVector,
    label: String,
    sub: String?,
    canRequest: Boolean,
    isAdded: Boolean,
    onAdd: () -> Unit,
) {
    Row2(icon, label, sub, tint = if (isAdded) tones.good else MaterialTheme.colorScheme.primary) {
        when {
            isAdded -> Icon(Icons.Rounded.CheckCircle, null, tint = tones.good)
            canRequest -> SmallButton(stringResource(R.string.add), onClick = onAdd)
        }
    }
}

@Composable
private fun Hero(states: DevStates, canToggle: Boolean) {
    val active = states.activeCount(Toggles.wifiSupported)
    val anyOn = active > 0
    val color = when {
        !canToggle -> tones.warn
        states.dev -> tones.good
        anyOn -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        StatusRing(
            color = color,
            progress = when {
                !canToggle -> 0.3f
                states.dev -> 1f
                anyOn -> 0.5f
                else -> 0f
            },
            spinning = false,
            size = 196.dp,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    if (states.dev) Icons.Rounded.DeveloperMode else Icons.Rounded.CodeOff,
                    null,
                    Modifier.size(32.dp),
                    tint = color,
                )
                Text(
                    if (states.dev) stringResource(R.string.st_on) else stringResource(R.string.st_off),
                    style = MaterialTheme.typography.displaySmall,
                    color = color,
                )
                Text(
                    when {
                        !canToggle -> stringResource(R.string.tile_set_up)
                        anyOn -> stringResource(R.string.active_count, active)
                        else -> stringResource(R.string.all_off)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (anyOn) {
            Gap(10.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (states.dev) Chip(stringResource(R.string.chip_dev), tones.good)
                if (states.usb) Chip("USB", tones.good)
                if (Toggles.wifiSupported && states.wifi) Chip("Wi-Fi", tones.good)
            }
        }
    }
}

@Composable
private fun PowerButton(on: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(58.dp),
        shape = RoundedCornerShape(30.dp),
        colors = if (on) ButtonDefaults.buttonColors(
            containerColor = tones.card,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) else ButtonDefaults.buttonColors(),
    ) {
        Icon(Icons.Rounded.PowerSettingsNew, null)
        Spacer(Modifier.width(10.dp))
        Text(
            if (on) stringResource(R.string.turn_off) else stringResource(R.string.turn_on),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
