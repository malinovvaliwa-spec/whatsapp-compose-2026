package com.mindorks.sample.whatsapp.screen.chat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindorks.sample.whatsapp.screen.chat.FakeChatUiState
import com.mindorks.sample.whatsapp.ui.FakeChatColors

/**
 * The Fake Chat editor. Stateless: everything comes from [state] and callbacks.
 * The phone status bar, header and message list form the exported "chat surface";
 * the input bar is hidden while capturing or replaying.
 */
@Composable
fun ChatScreen(
    state: FakeChatUiState,
    draft: String,
    onDraftChange: (String) -> Unit,
    onBack: () -> Unit,
    onSend: () -> Unit,
    onSendAsChange: (Boolean) -> Unit,
    onFlip: (Long) -> Unit,
    onEditContact: () -> Unit,
    onClockClick: () -> Unit,
    onGallery: () -> Unit,
    onCamera: () -> Unit,
    onPaste: () -> Unit,
    onMenuAction: (ChatMenuAction) -> Unit,
    onStopReplay: () -> Unit
) {
    val editable = !state.editorHidden

    Box(
        Modifier
            .fillMaxSize()
            .background(FakeChatColors.Background)
    ) {
        Column(Modifier.fillMaxSize()) {
            PhoneStatusBar(
                clock = state.clock,
                editable = editable,
                onClockClick = onClockClick,
                background = FakeChatColors.ChatHeader
            )
            ChatHeader(
                profile = state.profile,
                editable = editable,
                onBack = onBack,
                onEditContact = onEditContact,
                onMenuAction = onMenuAction
            )
            MessageList(
                messages = state.visibleMessages,
                interactive = editable,
                instantScroll = state.capturing,
                onFlip = onFlip,
                modifier = Modifier.weight(1f)
            )
            if (editable) {
                ChatInputBar(
                    draft = draft,
                    onDraftChange = onDraftChange,
                    sendAsMe = state.sendAsMe,
                    onSendAsChange = onSendAsChange,
                    onSend = onSend,
                    onGallery = onGallery,
                    onPaste = onPaste,
                    onCamera = onCamera
                )
            }
        }

        if (state.replaying) {
            // Tap anywhere to stop the replay.
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onStopReplay
                    )
            )
            Text(
                text = "Replaying… tap to stop",
                color = FakeChatColors.TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(FakeChatColors.Chip)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}
