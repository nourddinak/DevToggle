package com.devtoggle.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.devtoggle.app.Lang
import com.devtoggle.app.Loc
import com.devtoggle.app.R

@Composable
private fun currentName(): String {
    val t = Loc.current()
    return if (t.isEmpty()) stringResource(R.string.system_default)
    else Loc.languages.firstOrNull { it.tag == t }?.native ?: stringResource(R.string.system_default)
}

/** Globe button for headers. */
@Composable
fun LanguageButton() {
    var open by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }) { Icon(Icons.Rounded.Language, stringResource(R.string.language)) }
    if (open) LanguageDialog { open = false }
}

/** "Language · English" row, inside a Panel. */
@Composable
fun LanguageRow() {
    var open by remember { mutableStateOf(false) }
    Row2(Icons.Rounded.Language, stringResource(R.string.language), currentName(), onClick = { open = true }) {
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
    }
    if (open) LanguageDialog { open = false }
}

@Composable
fun LanguageDialog(onClose: () -> Unit) {
    val current = Loc.current()
    var query by remember { mutableStateOf("") }
    val sysLabel = stringResource(R.string.system_default)
    val q = query.trim()
    val filtered = remember(q, sysLabel) {
        val sys = Lang("", sysLabel, "System default")
        val all = listOf(sys) + Loc.languages
        if (q.isEmpty()) all
        else all.filter {
            it.native.contains(q, ignoreCase = true) ||
                it.english.contains(q, ignoreCase = true) ||
                it.tag.contains(q, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onClose,
        icon = { Icon(Icons.Rounded.Language, null) },
        title = { Text("${stringResource(R.string.language)} (${Loc.languages.size})") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.search)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, Modifier.size(20.dp)) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(Modifier.heightIn(max = 380.dp)) {
                    items(filtered, key = { it.tag.ifEmpty { "_sys" } }) { item ->
                        val selected = item.tag == current
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable {
                                    onClose()
                                    if (item.tag != current) Loc.set(item.tag)
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    item.native,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                                if (item.tag.isNotEmpty() && !item.native.equals(item.english, ignoreCase = true)) {
                                    Text(
                                        item.english,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (selected) {
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.Rounded.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } },
    )
}
