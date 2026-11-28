package com.mindorks.sample.whatsapp.screen.chat.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.AlertDialog
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextFieldColors
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindorks.sample.whatsapp.data.model.ChatProfile
import com.mindorks.sample.whatsapp.ui.FakeChatColors
import com.mindorks.sample.whatsapp.util.Avatar
import com.mindorks.sample.whatsapp.util.imageModel

@Composable
fun dialogFieldColors(): TextFieldColors = TextFieldDefaults.outlinedTextFieldColors(
    textColor = FakeChatColors.TextPrimary,
    cursorColor = FakeChatColors.Accent,
    focusedBorderColor = FakeChatColors.Accent,
    unfocusedBorderColor = FakeChatColors.TextSecondary,
    focusedLabelColor = FakeChatColors.Accent,
    unfocusedLabelColor = FakeChatColors.TextSecondary
)

/** Name / status / photo editor. An empty status hides the status line. */
@Composable
fun EditContactDialog(
    profile: ChatProfile,
    onPickAvatar: () -> Unit,
    onRemoveAvatar: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (name: String, status: String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var status by rememberSaveable { mutableStateOf(profile.status) }

    AlertDialog(
        onDismissRequest = onDismiss,
        backgroundColor = FakeChatColors.Header,
        contentColor = FakeChatColors.TextPrimary,
        title = { Text(text = "Edit contact", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(
                        name = name.ifBlank { "Contact" },
                        model = imageModel(profile.avatarUri),
                        size = 64.dp,
                        modifier = Modifier.clickable(onClick = onPickAvatar)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        TextButton(onClick = onPickAvatar) {
                            Text(text = "Choose photo", color = FakeChatColors.Accent)
                        }
                        if (profile.avatarUri != null) {
                            TextButton(onClick = onRemoveAvatar) {
                                Text(text = "Remove photo", color = FakeChatColors.TextSecondary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    colors = dialogFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = status,
                    onValueChange = { status = it },
                    label = { Text("Status (leave empty to hide)") },
                    singleLine = true,
                    colors = dialogFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.trim().ifEmpty { "Contact" }, status.trim()) }) {
                Text(text = "Save", color = FakeChatColors.Accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = FakeChatColors.TextSecondary)
            }
        }
    )
}

/** Edits the fake phone clock shown in the status bar (and in exports). */
@Composable
fun ClockDialog(clock: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var value by rememberSaveable { mutableStateOf(clock) }
    AlertDialog(
        onDismissRequest = onDismiss,
        backgroundColor = FakeChatColors.Header,
        contentColor = FakeChatColors.TextPrimary,
        title = { Text(text = "Phone clock", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { if (it.length <= 8) value = it },
                label = { Text("Time (HH:mm)") },
                singleLine = true,
                colors = dialogFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(value) }) {
                Text(text = "Save", color = FakeChatColors.Accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = FakeChatColors.TextSecondary)
            }
        }
    )
}

@Composable
fun ClearChatDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        backgroundColor = FakeChatColors.Header,
        contentColor = FakeChatColors.TextPrimary,
        title = { Text(text = "Clear chat?", fontWeight = FontWeight.Bold) },
        text = { Text(text = "All messages in this conversation will be deleted.", color = FakeChatColors.TextSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = "Clear", color = FakeChatColors.Accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = FakeChatColors.TextSecondary)
            }
        }
    )
}
