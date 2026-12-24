package com.sandappbox.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.sandappbox.data.Contact
import kotlinx.coroutines.delay

/** Up to three digits is how emergency and service numbers look around the world. */
fun looksLikeEmergencyNumber(number: String): Boolean = number.count { it.isDigit() } in 2..3

@Composable
fun PhoneApp(model: SandboxViewModel) {
    var number by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        AppBar("Phone", model::goHome)
        LazyColumn(Modifier.weight(1f)) {
            item {
                Text(
                    "Pretend calls only. In an emergency, use your real phone app.",
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            items(model.data.calls) { call ->
                ListItem(
                    headlineContent = { Text(model.nameFor(call.number)) },
                    supportingContent = { Text("${dateTime(call.at)} · ${duration(call.seconds)}") },
                    modifier = Modifier.clickable { number = call.number },
                )
            }
        }
        Text(
            number.ifEmpty { "Enter a number" },
            Modifier.fillMaxWidth().padding(8.dp),
            style = MaterialTheme.typography.headlineMedium,
            color = if (number.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        for (row in listOf("123", "456", "789", "*0#")) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 32.dp)) {
                for (key in row) {
                    TextButton(onClick = { if (number.length < 16) number += key }, Modifier.weight(1f)) {
                        Text(key.toString(), style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 8.dp)) {
            Box(Modifier.weight(1f))
            Button(onClick = { model.startCall(number) }, Modifier.weight(1f), enabled = number.isNotEmpty()) {
                Icon(Icons.Default.Call, "Call")
            }
            TextButton(onClick = { number = number.dropLast(1) }, Modifier.weight(1f), enabled = number.isNotEmpty()) {
                Text("Erase")
            }
        }
    }
}

private fun duration(seconds: Int) = "%d:%02d".format(seconds / 60, seconds % 60)

/** Covers the open app while a pretend call is running. */
@Composable
fun CallScreen(model: SandboxViewModel, number: String) {
    val emergency = looksLikeEmergencyNumber(number)
    var elapsed by rememberSaveable { mutableIntStateOf(-RINGING_SECONDS) }
    LaunchedEffect(Unit) {
        while (!emergency) {
            delay(1000)
            elapsed++
        }
    }
    val hangUp = { model.endCall(elapsed.coerceAtLeast(0)) }
    BackHandler(onBack = hangUp)

    Column(
        // clickable swallows taps that would otherwise reach the app underneath.
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .clickable(interactionSource = null, indication = null) {}.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(model.nameFor(number), style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
        if (emergency) {
            Text(
                "This is NOT a real call. For an emergency, leave SandAppBox and call from your real phone app.",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        } else {
            Text(
                if (elapsed < 0) "Ringing…" else duration(elapsed),
                style = MaterialTheme.typography.titleLarge,
            )
            Text("Pretend call. Nobody is on the line.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Button(
            onClick = hangUp,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC0392B), contentColor = Color.White),
        ) { Text("Hang up") }
    }
}

private const val RINGING_SECONDS = 3

@Composable
fun ContactsApp(model: SandboxViewModel) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Contact?>(null) }
    Column(Modifier.fillMaxSize()) {
        AppBar("Contacts", model::goHome) {
            IconButton(onClick = { adding = true }) { Icon(Icons.Default.Add, "Add contact") }
        }
        if (model.data.contacts.isEmpty()) EmptyState("No contacts in this box. Tap + to add one.")
        LazyColumn {
            items(model.data.contacts.sortedBy { it.name.lowercase() }, key = { it.id }) { contact ->
                ListItem(
                    headlineContent = { Text(contact.name) },
                    supportingContent = { Text(contact.number) },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { model.startCall(contact.number) }) {
                                Icon(Icons.Default.Call, "Call ${contact.name}")
                            }
                            IconButton(onClick = { model.openChat(contact.number) }) {
                                Icon(Icons.Default.Email, "Message ${contact.name}")
                            }
                            IconButton(onClick = { deleting = contact }) {
                                Icon(Icons.Default.Delete, "Delete ${contact.name}")
                            }
                        }
                    },
                )
            }
        }
    }
    if (adding) {
        FieldsDialog("New contact", listOf("Name", "Number"), "Save", { adding = false }) { (name, number) ->
            adding = false
            model.addContact(name, number)
        }
    }
    deleting?.let { contact ->
        ConfirmDialog(
            "Delete ${contact.name}?",
            "The contact is removed from this box.",
            "Delete",
            onDismiss = { deleting = null },
        ) {
            deleting = null
            model.deleteContact(contact.id)
        }
    }
}

@Composable
fun MessagesApp(model: SandboxViewModel) {
    val chat = model.chatNumber
    if (chat != null) {
        ChatScreen(model, chat)
        return
    }
    var composing by rememberSaveable { mutableStateOf(false) }
    val chats = model.data.messages.groupBy { it.number }.values.map { it.last() }.sortedByDescending { it.at }
    Column(Modifier.fillMaxSize()) {
        AppBar("Messages", model::goHome) {
            IconButton(onClick = { composing = true }) { Icon(Icons.Default.Add, "New message") }
        }
        if (chats.isEmpty()) EmptyState("No messages yet. Tap + to start a chat.\nReplies are automatic; nothing is really sent.")
        LazyColumn {
            items(chats, key = { it.number }) { last ->
                ListItem(
                    headlineContent = { Text(model.nameFor(last.number)) },
                    supportingContent = { Text(last.text, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.clickable { model.openChat(last.number) },
                )
            }
        }
    }
    if (composing) {
        FieldsDialog("New message", listOf("Number"), "Next", { composing = false }) { (number) ->
            composing = false
            model.openChat(number)
        }
    }
}

@Composable
private fun ChatScreen(model: SandboxViewModel, number: String) {
    var draft by rememberSaveable(number) { mutableStateOf("") }
    val messages = model.data.messages.filter { it.number == number }
    val list = rememberLazyListState()
    LaunchedEffect(messages.size) { if (messages.isNotEmpty()) list.animateScrollToItem(messages.lastIndex) }
    BackHandler { model.chatNumber = null }

    Column(Modifier.fillMaxSize()) {
        AppBar(model.nameFor(number), { model.chatNumber = null }) {
            if (messages.isNotEmpty()) {
                IconButton(onClick = { model.deleteChat(number) }) { Icon(Icons.Default.Delete, "Delete chat") }
            }
        }
        LazyColumn(
            Modifier.weight(1f),
            state = list,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(messages) { message ->
                Box(
                    Modifier.fillMaxWidth(),
                    contentAlignment = if (message.fromMe) Alignment.CenterEnd else Alignment.CenterStart,
                ) {
                    val colors = MaterialTheme.colorScheme
                    Text(
                        message.text,
                        Modifier.widthIn(max = 280.dp).clip(RoundedCornerShape(16.dp))
                            .background(if (message.fromMe) colors.primaryContainer else colors.surfaceVariant)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        color = if (message.fromMe) colors.onPrimaryContainer else colors.onSurface,
                    )
                }
            }
        }
        Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message") },
                maxLines = 4,
            )
            IconButton(
                enabled = draft.isNotBlank(),
                onClick = {
                    model.sendMessage(number, draft.trim())
                    draft = ""
                },
            ) { Icon(Icons.AutoMirrored.Filled.Send, "Send") }
        }
    }
}
