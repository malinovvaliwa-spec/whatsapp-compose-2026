package com.mindorks.sample.whatsapp.screen.chat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SignalCellular4Bar
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindorks.sample.whatsapp.data.model.ChatProfile
import com.mindorks.sample.whatsapp.ui.FakeChatColors
import com.mindorks.sample.whatsapp.util.Avatar
import com.mindorks.sample.whatsapp.util.imageModel

enum class ChatMenuAction(val label: String) {
    SCREENSHOT("Save screenshot"),
    VIDEO("Save video"),
    REPLAY("Replay chat"),
    EDIT_CONTACT("Edit contact"),
    CLEAR("Clear chat"),
    HOW_TO("How to use")
}

/** Fake phone status bar: editable clock on the left, signal / wifi / battery on the right. */
@Composable
fun PhoneStatusBar(
    clock: String,
    editable: Boolean,
    onClockClick: () -> Unit,
    background: Color = FakeChatColors.ChatHeader
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .height(26.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = clock,
            color = FakeChatColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable(enabled = editable, onClick = onClockClick)
        )
        Spacer(Modifier.weight(1f))
        StatusIcon(Icons.Filled.SignalCellular4Bar, "Signal")
        Spacer(Modifier.width(4.dp))
        StatusIcon(Icons.Filled.Wifi, "Wi-Fi")
        Spacer(Modifier.width(4.dp))
        StatusIcon(Icons.Filled.BatteryFull, "Battery")
    }
}

@Composable
private fun StatusIcon(icon: ImageVector, description: String) {
    Icon(
        imageVector = icon,
        contentDescription = description,
        tint = FakeChatColors.TextPrimary,
        modifier = Modifier.size(15.dp)
    )
}

/** WhatsApp chat header: back, avatar, name + status, video, voice, overflow menu. */
@Composable
fun ChatHeader(
    profile: ChatProfile,
    editable: Boolean,
    onBack: () -> Unit,
    onEditContact: () -> Unit,
    onMenuAction: (ChatMenuAction) -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(FakeChatColors.ChatHeader)
            .height(58.dp)
            .padding(end = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { if (editable) onBack() }, modifier = Modifier.width(40.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = FakeChatColors.TextPrimary
            )
        }
        Avatar(
            name = profile.name,
            model = imageModel(profile.avatarUri),
            size = 36.dp,
            modifier = Modifier.clickable(enabled = editable, onClick = onEditContact)
        )
        Spacer(Modifier.width(10.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(enabled = editable, onClick = onEditContact)
        ) {
            Text(
                text = profile.name,
                color = FakeChatColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (profile.status.isNotBlank()) {
                Text(
                    text = profile.status,
                    color = FakeChatColors.TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        IconButton(onClick = { }) {
            Icon(Icons.Filled.Videocam, contentDescription = "Video call", tint = FakeChatColors.TextPrimary)
        }
        IconButton(onClick = { }) {
            Icon(Icons.Filled.Call, contentDescription = "Voice call", tint = FakeChatColors.TextPrimary)
        }
        Box {
            IconButton(onClick = { if (editable) menuOpen = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Menu", tint = FakeChatColors.TextPrimary)
            }
            DropdownMenu(
                expanded = menuOpen && editable,
                onDismissRequest = { menuOpen = false },
                modifier = Modifier.background(FakeChatColors.ChatHeader)
            ) {
                ChatMenuAction.values().forEach { action ->
                    DropdownMenuItem(onClick = {
                        menuOpen = false
                        onMenuAction(action)
                    }) {
                        Text(text = action.label, color = FakeChatColors.TextPrimary, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
