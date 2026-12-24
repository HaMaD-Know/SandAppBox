package com.sandappbox.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sandappbox.SandboxViewModel
import com.sandappbox.data.BoxInfo

@Composable
fun BoxListScreen(model: SandboxViewModel) {
    var creating by rememberSaveable { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<BoxInfo?>(null) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { creating = true },
                // The button hides its text from screen readers and relies on the icon's label.
                icon = { Icon(Icons.Default.Add, "New box") },
                text = { Text("New box") },
            )
        },
    ) { insets ->
        LazyColumn(
            Modifier.fillMaxSize().padding(insets),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("SandAppBox", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Each box is a separate pretend phone. It has no access to your real contacts, " +
                        "messages, photos, files, camera or the internet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
            }
            if (model.boxes.isEmpty()) {
                item { Text("No boxes yet. Tap New box to make your first one.") }
            }
            items(model.boxes, key = { it.id }) { box ->
                Card(onClick = { model.enter(box) }, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(start = 20.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                box.name,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "Created ${dateTime(box.createdAt)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { deleting = box }) {
                            Icon(Icons.Default.Delete, "Delete ${box.name}")
                        }
                    }
                }
            }
        }
    }

    if (creating) {
        FieldsDialog(
            title = "New box",
            fields = listOf("Name"),
            confirm = "Create",
            onDismiss = { creating = false },
        ) { (name) ->
            creating = false
            model.createBox(name)
        }
    }
    deleting?.let { box ->
        ConfirmDialog(
            title = "Delete ${box.name}?",
            text = "Everything in this box is erased. Your real phone is not affected.",
            confirm = "Delete",
            onDismiss = { deleting = null },
        ) {
            deleting = null
            model.deleteBox(box)
        }
    }
}
