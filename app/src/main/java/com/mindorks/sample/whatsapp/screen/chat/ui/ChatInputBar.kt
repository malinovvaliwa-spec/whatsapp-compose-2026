package com.mindorks.sample.whatsapp.screen.chat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindorks.sample.whatsapp.R
import com.mindorks.sample.whatsapp.ui.FakeChatColors

/**
 * Editor-only composer (never exported): "Send as: You / Them" switch, message field,
 * attach (gallery / paste), camera, and a mic button that turns into send when there is text.
 */
@Composable
fun ChatInputBar(
    draft: String,
    onDraftChange: (String) -> Unit,
    sendAsMe: Boolean,
    onSendAsChange: (Boolean) -> Unit,
    onSend: () -> Unit,
    onGallery: () -> Unit,
    onPaste: () -> Unit,
    onCamera: () -> Unit
) {
    var attachMenuOpen by remember { mutableStateOf(false) }
    val hasText = draft.isNotBlank()

    Column(
        Modifier
            .fillMaxWidth()
            .background(FakeChatColors.Background)
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        ) {
            Text(text = "Send as:", color = FakeChatColors.TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.width(8.dp))
            SendAsPill(label = "You", selected = sendAsMe) { onSendAsChange(true) }
            Spacer(Modifier.width(6.dp))
            SendAsPill(label = "Them", selected = !sendAsMe) { onSendAsChange(false) }
        }

        Row(verticalAlignment = Alignment.Bottom) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(FakeChatColors.InputBackground)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.EmojiEmotions,
                    contentDescription = null,
                    tint = FakeChatColors.TextSecondary,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(24.dp)
                )
                BasicTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    textStyle = TextStyle(color = FakeChatColors.TextPrimary, fontSize = 16.sp),
                    cursorBrush = SolidColor(FakeChatColors.Accent),
                    maxLines = 6,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 12.dp)
                        .onPreviewKeyEvent { event ->
                            // Hardware keyboard: Enter sends, Shift+Enter inserts a newline.
                            if (event.type == KeyEventType.KeyDown && event.key == Key.Enter && !event.isShiftPressed) {
                                if (draft.isNotBlank()) onSend()
                                true
                            } else {
                                false
                            }
                        },
                    decorationBox = { innerTextField ->
                        Box {
                            if (draft.isEmpty()) {
                                Text(text = "Message", color = FakeChatColors.TextSecondary, fontSize = 16.sp)
                            }
                            innerTextField()
                        }
                    }
                )
                Box {
                    IconButton(onClick = { attachMenuOpen = true }) {
                        Icon(
                            imageVector = Icons.Filled.AttachFile,
                            contentDescription = "Attach image",
                            tint = FakeChatColors.TextSecondary
                        )
                    }
                    DropdownMenu(
                        expanded = attachMenuOpen,
                        onDismissRequest = { attachMenuOpen = false },
                        modifier = Modifier.background(FakeChatColors.Header)
                    ) {
                        DropdownMenuItem(onClick = {
                            attachMenuOpen = false
                            onGallery()
                        }) {
                            Text(text = "Gallery", color = FakeChatColors.TextPrimary)
                        }
                        DropdownMenuItem(onClick = {
                            attachMenuOpen = false
                            onPaste()
                        }) {
                            Text(text = "Paste image from clipboard", color = FakeChatColors.TextPrimary)
                        }
                    }
                }
                if (draft.isEmpty()) {
                    IconButton(onClick = onCamera) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Camera",
                            tint = FakeChatColors.TextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(FakeChatColors.Accent)
                    .clickable { if (hasText) onSend() },
                contentAlignment = Alignment.Center
            ) {
                if (hasText) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_send),
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Voice message",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SendAsPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        color = if (selected) Color.White else FakeChatColors.TextSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) FakeChatColors.Accent else FakeChatColors.InputBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 5.dp)
    )
}
