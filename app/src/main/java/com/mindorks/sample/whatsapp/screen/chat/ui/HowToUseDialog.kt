package com.mindorks.sample.whatsapp.screen.chat.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.AlertDialog
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindorks.sample.whatsapp.ui.FakeChatColors

private val HowToItems = listOf(
    "Change the contact's photo, name or status" to "Tap the round picture or the name at the top (or ⋮ → Edit contact). Clear the status to hide it.",
    "Change the phone clock" to "Tap the time in the top-left corner.",
    "Send a message" to "Type in the bottom box and tap the green button. On a hardware keyboard, Enter sends and Shift + Enter adds a new line.",
    "Send as the other person" to "Pick You or Them in the \"Send as\" switch above the box before sending.",
    "Send an image" to "Tap 📎 for Gallery or Paste image from clipboard, or tap the camera icon. Any text in the box becomes the caption.",
    "Move a message to the other side" to "Double-tap the bubble.",
    "Save a screenshot" to "⋮ → Save screenshot. Saved to Pictures/FakeChat, then you can share it.",
    "Make a chat-story video" to "⋮ → Save video. Messages appear one by one (2 s each, 30 fps). Saved to Movies/FakeChat. You can cancel anytime.",
    "Watch the chat play back" to "⋮ → Replay chat (one message every 2 seconds). Tap the screen or press Back to stop.",
    "Start over" to "⋮ → Clear chat.",
    "Use a contact from the list" to "Tap the back arrow and pick a contact.",
    "Clean exports" to "The Send as switch, input bar, menus and dialogs never appear in screenshots or videos. Your chat is saved on the device."
)

@Composable
fun HowToUseDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        backgroundColor = FakeChatColors.Header,
        contentColor = FakeChatColors.TextPrimary,
        title = { Text(text = "How to use Fake Chat", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                HowToItems.forEach { (title, body) ->
                    Text(
                        text = title,
                        color = FakeChatColors.Accent,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                    Text(text = body, color = FakeChatColors.TextPrimary, fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Got it", color = FakeChatColors.Accent)
            }
        }
    )
}
