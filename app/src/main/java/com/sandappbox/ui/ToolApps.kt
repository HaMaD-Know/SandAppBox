package com.sandappbox.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sandappbox.SandboxViewModel
import com.sandappbox.data.BoxInfo
import com.sandappbox.data.Calculator

@Composable
fun NotesApp(model: SandboxViewModel) {
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val open = model.data.notes.find { it.id == openId }
    if (open != null) {
        val close = {
            if (open.text.isBlank()) model.deleteNote(open.id)
            openId = null
        }
        BackHandler(onBack = close)
        Column(Modifier.fillMaxSize()) {
            AppBar("Note", close) {
                IconButton(
                    onClick = {
                        model.deleteNote(open.id)
                        openId = null
                    },
                ) { Icon(Icons.Default.Delete, "Delete note") }
            }
            TextField(
                value = open.text,
                onValueChange = { model.editNote(open.id, it) },
                modifier = Modifier.fillMaxSize().padding(12.dp),
                placeholder = { Text("Write something. It stays in this box.") },
            )
        }
        return
    }
    Column(Modifier.fillMaxSize()) {
        AppBar("Notes", model::goHome) {
            IconButton(onClick = { openId = model.addNote() }) { Icon(Icons.Default.Add, "New note") }
        }
        if (model.data.notes.isEmpty()) EmptyState("No notes yet. Tap + to write one.")
        LazyColumn {
            items(model.data.notes.sortedByDescending { it.updatedAt }, key = { it.id }) { note ->
                ListItem(
                    headlineContent = {
                        Text(note.text.trim().ifEmpty { "Empty note" }, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    },
                    supportingContent = { Text(dateTime(note.updatedAt)) },
                    modifier = Modifier.clickable { openId = note.id },
                )
            }
        }
    }
}

@Composable
fun CalculatorApp(model: SandboxViewModel) {
    var input by rememberSaveable { mutableStateOf("") }
    var failed by rememberSaveable { mutableStateOf(false) }
    val press = { key: String ->
        failed = false
        when (key) {
            "C" -> input = ""
            "⌫" -> input = input.dropLast(1)
            "=" -> Calculator.evaluate(input)?.let { input = it.replace('-', '−').replace("E−", "E-") }
                ?: run { failed = input.isNotEmpty() }
            else -> if (input.length < 60) input += key
        }
    }
    Column(Modifier.fillMaxSize()) {
        AppBar("Calculator", model::goHome)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState(), reverseScrolling = true).padding(24.dp),
            verticalArrangement = Arrangement.Bottom,
        ) {
            Text(
                input.ifEmpty { "0" },
                Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.End,
            )
            if (failed) {
                Text(
                    "Can't work that out",
                    Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.End,
                )
            }
        }
        val rows = listOf(
            listOf("C", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "="),
        )
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in rows) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (key in row) {
                        // "=" takes two columns so the last row lines up with the others.
                        val size = Modifier.weight(if (key == "=") 2.12f else 1f).height(56.dp)
                        val label = @Composable { Text(key, style = MaterialTheme.typography.titleLarge) }
                        val none = PaddingValues(0.dp)
                        when {
                            key == "=" -> Button({ press(key) }, size, contentPadding = none) { label() }
                            key[0].isDigit() || key == "." ->
                                FilledTonalButton({ press(key) }, size, contentPadding = none) { label() }
                            else -> OutlinedButton({ press(key) }, size, contentPadding = none) { label() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsApp(model: SandboxViewModel, box: BoxInfo) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        AppBar("Settings", model::goHome)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text("Wallpaper", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Wallpapers.forEachIndexed { index, (name, brush) ->
                    val selected = model.data.wallpaper == index
                    Column(
                        Modifier.weight(1f).height(96.dp).clip(RoundedCornerShape(12.dp)).background(brush)
                            .selectable(selected) { model.setWallpaper(index) }.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        if (selected) Icon(Icons.Default.Check, null, tint = Color.White)
                        Text(name, color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Text("About this box", style = MaterialTheme.typography.titleMedium)
            for ((label, value) in listOf(
                "Name" to box.name,
                "Created" to dateTime(box.createdAt),
                "Phone number" to "555-0199 (made up)",
                "Internet, contacts, SMS, camera, files" to "Blocked. The app has no permission to use them.",
            )) {
                ListItem(headlineContent = { Text(label) }, supportingContent = { Text(value) })
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { confirming = true }, Modifier.fillMaxWidth()) { Text("Reset this box") }
        }
    }
    if (confirming) {
        ConfirmDialog(
            title = "Reset ${box.name}?",
            text = "Notes, contacts, messages, calls and photos in this box are erased.",
            confirm = "Reset",
            onDismiss = { confirming = false },
            onConfirm = model::resetBox,
        )
    }
}
