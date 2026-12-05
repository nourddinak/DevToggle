package com.devtoggle.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devtoggle.app.R
import com.devtoggle.app.Shizuku
import com.devtoggle.app.Toggles
import com.devtoggle.app.data.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val STEPS = 3

/** First start: welcome, one-time permission (Shizuku or ADB), and tiles/widget setup. */
@Composable
fun Wizard(onDone: () -> Unit) {
    val ctx = LocalContext.current
    var step by rememberSaveable { mutableIntStateOf(0) }
    val next: () -> Unit = {
        if (step < STEPS - 1) step++
        else {
            Store.get(ctx).update { it.copy(onboarded = true) }
            onDone()
        }
    }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Dots(step)
        AnimatedContent(
            step,
            Modifier.weight(1f),
            transitionSpec = { slideInHorizontally { it } togetherWith slideOutHorizontally { -it } },
            label = "wizard",
        ) { s ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center) {
                when (s) {
                    0 -> Welcome(next)
                    1 -> PermissionStep(next)
                    else -> TilesStep(next)
                }
            }
        }
    }
}

@Composable
private fun Dots(step: Int) = Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center) {
    repeat(STEPS) { i ->
        Box(
            Modifier.padding(horizontal = 4.dp).height(8.dp).width(if (i == step) 28.dp else 8.dp).clip(CircleShape)
                .background(if (i <= step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        )
    }
}

@Composable
private fun Hero(icon: ImageVector, title: String, sub: String) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Badge(icon, size = 112.dp) }
    Gap(28.dp)
    Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    Gap(8.dp)
    Text(
        sub,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Gap(28.dp)
}

@Composable
private fun Welcome(next: () -> Unit) {
    Hero(Icons.Rounded.DeveloperMode, "DevToggle", stringResource(R.string.welcome_sub))
    Panel {
        Row2(Icons.Rounded.Bolt, stringResource(R.string.instant_toggles), stringResource(R.string.instant_toggles_sub))
        Row2(Icons.Rounded.Widgets, stringResource(R.string.quick_tiles), stringResource(R.string.add_to_shade))
        Row2(Icons.Rounded.Shield, stringResource(R.string.private_), stringResource(R.string.stays_on_phone))
    }
    Gap(12.dp)
    Panel { LanguageRow() }
    Gap(24.dp)
    BigButton(stringResource(R.string.start), onClick = next)
}

@Composable
private fun PermissionStep(next: () -> Unit) {
    val ctx = LocalContext.current
    val tick = ticker(1000)
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    var shizuku by remember { mutableStateOf(Shizuku.state(ctx)) }
    var granted by remember { mutableStateOf(Toggles.hasPermission(ctx)) }
    shizuku = remember(tick) { Shizuku.state(ctx) }
    granted = remember(tick) { Toggles.hasPermission(ctx) }

    DisposableEffect(Unit) {
        val l = Shizuku.observe {
            shizuku = Shizuku.state(ctx)
            granted = Toggles.hasPermission(ctx)
        }
        onDispose { Shizuku.remove(l) }
    }

    LaunchedEffect(shizuku) {
        if (!granted && shizuku == Shizuku.State.READY) {
            withContext(Dispatchers.IO) { Toggles.ensurePermission(ctx) }
            granted = Toggles.hasPermission(ctx)
        }
    }

    Hero(
        if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.Bolt,
        if (granted) stringResource(R.string.ready) else "Shizuku",
        if (granted) stringResource(R.string.perm_granted_sub) else stringResource(R.string.shizuku_sub),
    )

    Panel {
        Row2(Icons.Rounded.CheckCircle, stringResource(R.string.one_time_grant), stringResource(R.string.keeps_after_reboot), tint = tones.good)
        Row2(Icons.Rounded.Terminal, stringResource(R.string.adb_option), stringResource(R.string.adb_option_sub)) {
            SmallButton(if (copied) stringResource(R.string.copied) else stringResource(R.string.copy)) {
                val cm = ctx.getSystemService(ClipboardManager::class.java)
                cm?.setPrimaryClip(ClipData.newPlainText("ADB", Toggles.adbCommand(ctx)))
                copied = true
            }
        }
    }
    Gap(24.dp)

    when {
        granted -> BigButton(stringResource(R.string.next), Icons.Rounded.CheckCircle, onClick = next)
        shizuku == Shizuku.State.READY -> BigButton(
            if (busy) stringResource(R.string.granting) else stringResource(R.string.grant_with_shizuku),
            Icons.Rounded.Bolt,
            enabled = !busy,
        ) {
            busy = true
            scope.launch {
                withContext(Dispatchers.IO) { Toggles.ensurePermission(ctx) }
                granted = Toggles.hasPermission(ctx)
                busy = false
                if (granted) next()
            }
        }
        shizuku == Shizuku.State.NO_PERMISSION -> BigButton(stringResource(R.string.allow_in_shizuku), onClick = { Shizuku.requestPermission() })
        shizuku == Shizuku.State.NOT_RUNNING -> BigButton(stringResource(R.string.open_shizuku), onClick = { openShizuku(ctx) })
        else -> BigButton(stringResource(R.string.get_shizuku), onClick = { openUrl(ctx, "https://shizuku.rikka.app/download/") })
    }

    if (!granted && shizuku == Shizuku.State.NOT_RUNNING) Text(
        stringResource(R.string.start_shizuku_come_back),
        Modifier.fillMaxWidth().padding(top = 8.dp),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (!granted) TextButton(onClick = next, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Text(stringResource(R.string.later))
    }
}

@Composable
private fun TilesStep(next: () -> Unit) {
    val ctx = LocalContext.current
    val tick = ticker(1500)
    val widgetAdded = remember(tick) { Toggles.hasWidget(ctx) }

    Hero(Icons.Rounded.DashboardCustomize, stringResource(R.string.tiles_title), stringResource(R.string.add_to_shade))
    TilesAdderPanel()
    Gap(12.dp)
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
    Gap(24.dp)
    BigButton(stringResource(R.string.done), Icons.Rounded.CheckCircle, onClick = next)
}
