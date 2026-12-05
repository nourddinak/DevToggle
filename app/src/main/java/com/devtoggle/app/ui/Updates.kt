package com.devtoggle.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.devtoggle.app.R
import com.devtoggle.app.Updater
import com.devtoggle.app.core.plainNotes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Shows a bottom sheet when a newer version is out. "Later" hides it until the app opens again. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateSheet() {
    val ctx = LocalContext.current
    val available by Updater.available.collectAsState()
    var dismissed by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { withContext(Dispatchers.IO) { Updater.checkOnOpen(ctx) } }

    val r = available ?: return
    if (dismissed == r.version) return
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close = { scope.launch { sheet.hide() }.invokeOnCompletion { dismissed = r.version } }

    ModalBottomSheet(onDismissRequest = { dismissed = r.version }, sheetState = sheet) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Badge(Icons.Rounded.SystemUpdate, size = 64.dp)
            Text(stringResource(R.string.update_ready), style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(R.string.update_versions, r.version, Updater.installed(ctx)),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (r.notes.isNotBlank()) Text(
                plainNotes(r.notes),
                Modifier.fillMaxWidth().heightIn(max = 220.dp).verticalScroll(rememberScrollState()),
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { close() }, Modifier.weight(1f), shape = RoundedCornerShape(18.dp)) {
                    Text(stringResource(R.string.later))
                }
                Button(onClick = { openUrl(ctx, r.apkUrl); close() }, Modifier.weight(1f), shape = RoundedCornerShape(18.dp)) {
                    Text(stringResource(R.string.update))
                }
            }
            TextButton(onClick = { openUrl(ctx, r.pageUrl) }, Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.whats_new))
            }
        }
    }
}
