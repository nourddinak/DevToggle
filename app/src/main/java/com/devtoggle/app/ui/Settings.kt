package com.devtoggle.app.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.devtoggle.app.R
import com.devtoggle.app.Shizuku
import com.devtoggle.app.Toggles
import com.devtoggle.app.Updater
import com.devtoggle.app.data.Snapshot
import com.devtoggle.app.data.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(snap: Snapshot, nav: Nav) {
    val ctx = LocalContext.current
    val tick = ticker()
    var shizuku by remember { mutableStateOf(Shizuku.state(ctx)) }
    var hasPerm by remember { mutableStateOf(Toggles.hasPermission(ctx)) }
    var widgetAdded by remember { mutableStateOf(Toggles.hasWidget(ctx)) }
    shizuku = remember(tick) { Shizuku.state(ctx) }
    hasPerm = remember(tick) { Toggles.hasPermission(ctx) }
    widgetAdded = remember(tick) { Toggles.hasWidget(ctx) }

    DisposableEffect(Unit) {
        val l = Shizuku.observe {
            shizuku = Shizuku.state(ctx)
            hasPerm = Toggles.hasPermission(ctx)
        }
        onDispose { Shizuku.remove(l) }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Header(stringResource(R.string.settings), nav::back)

        Title(stringResource(R.string.language))
        Panel { LanguageRow() }

        Title(stringResource(R.string.qs_tiles))
        TilesAdderPanel()
        Gap(10.dp)
        Panel {
            Row2(
                Icons.Rounded.Widgets,
                stringResource(R.string.widget),
                null,
                tint = if (widgetAdded) tones.good else MaterialTheme.colorScheme.primary,
            ) {
                if (widgetAdded) Icon(Icons.Rounded.CheckCircle, null, tint = tones.good)
                else SmallButton(stringResource(R.string.add)) {
                    if (!Toggles.requestPinWidget(ctx)) {
                        Toast.makeText(ctx, R.string.st_unavailable, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        Title(stringResource(R.string.permissions))
        Panel {
            Row2(
                Icons.Rounded.Shield,
                stringResource(R.string.write_perm),
                if (hasPerm) stringResource(R.string.keeps_after_reboot) else stringResource(R.string.perm_needed),
                tint = if (hasPerm) tones.good else tones.warn,
            ) {
                if (hasPerm) Icon(Icons.Rounded.CheckCircle, null, tint = tones.good)
                else SmallButton(stringResource(R.string.fix_it)) { nav.go(Route.FIX) }
            }
            Row2(
                Icons.Rounded.Bolt,
                "Shizuku",
                when (shizuku) {
                    Shizuku.State.READY -> stringResource(R.string.ready)
                    Shizuku.State.NO_PERMISSION -> stringResource(R.string.needs_permission)
                    Shizuku.State.NOT_RUNNING -> stringResource(R.string.not_running)
                    Shizuku.State.NOT_INSTALLED -> stringResource(R.string.not_installed)
                },
                tint = if (shizuku == Shizuku.State.READY) tones.good else MaterialTheme.colorScheme.primary,
            ) {
                when (shizuku) {
                    Shizuku.State.READY -> Icon(Icons.Rounded.CheckCircle, null, tint = tones.good)
                    Shizuku.State.NO_PERMISSION -> SmallButton(stringResource(R.string.allow)) { Shizuku.requestPermission() }
                    Shizuku.State.NOT_RUNNING -> SmallButton(stringResource(R.string.open)) { openShizuku(ctx) }
                    Shizuku.State.NOT_INSTALLED -> SmallButton(stringResource(R.string.get)) { openUrl(ctx, "https://shizuku.rikka.app/download/") }
                }
            }
        }

        Title(stringResource(R.string.updates))
        Updates(snap)

        Title(stringResource(R.string.about))
        Panel {
            Row2(Icons.Rounded.DeveloperMode, "DevToggle ${Updater.installed(ctx)}", stringResource(R.string.no_ads))
            Row2(
                Icons.Rounded.SystemUpdate,
                stringResource(R.string.releases),
                "github.com/nourddinak/DevToggle",
                onClick = { openUrl(ctx, "https://github.com/nourddinak/DevToggle/releases") },
            )
        }
        Gap(32.dp)
    }
}

@Composable
private fun Title(t: String) {
    Gap(20.dp)
    Text(
        t,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
}

@Composable
private fun Updates(snap: Snapshot) {
    val ctx = LocalContext.current
    val store = Store.get(ctx)
    val scope = rememberCoroutineScope()
    val available by Updater.available.collectAsState()
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }
    val upToDate = stringResource(R.string.up_to_date)
    val noGithub = stringResource(R.string.cant_reach_github)

    Panel {
        SwitchRow(
            Icons.Rounded.SystemUpdate,
            stringResource(R.string.check_auto),
            stringResource(R.string.asks_github),
            snap.autoUpdateCheck,
        ) { on ->
            store.update { it.copy(autoUpdateCheck = on) }
            Updater.schedule(ctx)
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                available?.let { stringResource(R.string.version_here, it.version) }
                    ?: result
                    ?: stringResource(R.string.you_have, Updater.installed(ctx)),
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = if (available != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (busy) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            else SmallButton(stringResource(R.string.check_now)) {
                busy = true
                result = null
                scope.launch {
                    runCatching { withContext(Dispatchers.IO) { Updater.check(ctx) } }
                        .onSuccess { if (it == null) result = upToDate }
                        .onFailure { result = noGithub }
                    busy = false
                }
            }
        }
    }
}
