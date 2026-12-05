package com.devtoggle.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devtoggle.app.R
import com.devtoggle.app.Shizuku
import com.devtoggle.app.Toggles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Checks write permission; one tap grants it permanently with Shizuku, or copies the ADB command. */
@Composable
fun FixIt(nav: Nav) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val tick = ticker(1500)
    var hasPerm by remember { mutableStateOf(Toggles.hasPermission(ctx)) }
    var shizuku by remember { mutableStateOf(Shizuku.state(ctx)) }
    var busy by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(tick) {
        if (!busy) {
            hasPerm = Toggles.hasPermission(ctx)
            shizuku = Shizuku.state(ctx)
        }
    }

    DisposableEffect(Unit) {
        val l = Shizuku.observe {
            hasPerm = Toggles.hasPermission(ctx)
            shizuku = Shizuku.state(ctx)
        }
        onDispose { Shizuku.remove(l) }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Header(stringResource(R.string.fix_it), nav::back)

        Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            StatusRing(
                color = if (hasPerm) tones.good else tones.warn,
                progress = if (hasPerm) 1f else 0.3f,
                spinning = busy,
                size = 170.dp,
            ) {
                Icon(
                    if (hasPerm) Icons.Rounded.VerifiedUser else Icons.Rounded.Build,
                    null,
                    Modifier.padding(8.dp),
                    tint = if (hasPerm) tones.good else tones.warn,
                )
            }
            Gap(14.dp)
            Text(
                when {
                    busy -> stringResource(R.string.granting)
                    hasPerm -> stringResource(R.string.all_good)
                    else -> stringResource(R.string.perm_needed)
                },
                style = MaterialTheme.typography.headlineSmall,
            )
            Gap(6.dp)
            Text(
                if (hasPerm) stringResource(R.string.keeps_after_reboot) else stringResource(R.string.shizuku_sub),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        if (hasPerm) {
            Panel {
                Row2(Icons.Rounded.CheckCircle, stringResource(R.string.write_perm), stringResource(R.string.ready), tint = tones.good) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = tones.good)
                }
            }
            return@Column
        }

        when (shizuku) {
            Shizuku.State.READY -> BigButton(
                if (busy) stringResource(R.string.granting) else stringResource(R.string.grant_with_shizuku),
                Icons.Rounded.Bolt,
                enabled = !busy,
            ) {
                busy = true
                scope.launch {
                    withContext(Dispatchers.IO) { Toggles.ensurePermission(ctx) }
                    hasPerm = Toggles.hasPermission(ctx)
                    Toggles.syncSurfaces(ctx)
                    busy = false
                }
            }
            Shizuku.State.NO_PERMISSION -> BigButton(stringResource(R.string.allow_in_shizuku), Icons.Rounded.Bolt) {
                Shizuku.requestPermission()
            }
            Shizuku.State.NOT_RUNNING -> BigButton(stringResource(R.string.open_shizuku), Icons.Rounded.Bolt) {
                openShizuku(ctx)
            }
            Shizuku.State.NOT_INSTALLED -> BigButton(stringResource(R.string.get_shizuku), Icons.Rounded.Bolt) {
                openUrl(ctx, "https://shizuku.rikka.app/download/")
            }
        }

        Gap(16.dp)
        Panel {
            Row2(
                Icons.Rounded.Bolt,
                "Shizuku",
                when (shizuku) {
                    Shizuku.State.READY -> stringResource(R.string.ready)
                    Shizuku.State.NO_PERMISSION -> stringResource(R.string.needs_permission)
                    Shizuku.State.NOT_RUNNING -> stringResource(R.string.not_running)
                    Shizuku.State.NOT_INSTALLED -> stringResource(R.string.not_installed)
                },
                tint = tones.warn,
            ) {
                when (shizuku) {
                    Shizuku.State.READY -> {}
                    Shizuku.State.NO_PERMISSION -> SmallButton(stringResource(R.string.allow)) { Shizuku.requestPermission() }
                    Shizuku.State.NOT_RUNNING -> SmallButton(stringResource(R.string.open)) { openShizuku(ctx) }
                    Shizuku.State.NOT_INSTALLED -> SmallButton(stringResource(R.string.get)) { openUrl(ctx, "https://shizuku.rikka.app/download/") }
                }
            }
        }

        Gap(10.dp)
        Panel {
            Row2(
                Icons.Rounded.Terminal,
                stringResource(R.string.adb_option),
                Toggles.adbCommand(ctx),
            ) {
                SmallButton(if (copied) stringResource(R.string.copied) else stringResource(R.string.copy)) {
                    val cm = ctx.getSystemService(ClipboardManager::class.java)
                    cm?.setPrimaryClip(ClipData.newPlainText("ADB", Toggles.adbCommand(ctx)))
                    copied = true
                }
            }
        }
        Gap(24.dp)
    }
}
