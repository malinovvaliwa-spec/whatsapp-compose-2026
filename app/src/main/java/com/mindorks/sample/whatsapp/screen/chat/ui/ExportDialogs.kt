package com.mindorks.sample.whatsapp.screen.chat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mindorks.sample.whatsapp.screen.chat.ExportProgress
import com.mindorks.sample.whatsapp.screen.chat.ExportResult
import com.mindorks.sample.whatsapp.ui.FakeChatColors

/** "Message X of Y" progress with Cancel. A separate window, so never captured. */
@Composable
fun ExportProgressDialog(progress: ExportProgress, onCancel: () -> Unit) {
    Dialog(
        onDismissRequest = { },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Column(
            Modifier
                .widthIn(min = 260.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(FakeChatColors.Header)
                .padding(24.dp)
        ) {
            Text(
                text = progress.title,
                color = FakeChatColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            val fraction = if (progress.total <= 0) 0f else progress.current.toFloat() / progress.total
            LinearProgressIndicator(
                progress = fraction,
                color = FakeChatColors.Accent,
                backgroundColor = FakeChatColors.Background,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Message ${progress.current} of ${progress.total}",
                color = FakeChatColors.TextSecondary,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onCancel, modifier = Modifier.align(Alignment.End)) {
                Text(text = "Cancel", color = FakeChatColors.Accent)
            }
        }
    }
}

@Composable
fun ExportResultDialog(result: ExportResult, onShare: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        backgroundColor = FakeChatColors.Header,
        contentColor = FakeChatColors.TextPrimary,
        title = { Text(text = "Saved", fontWeight = FontWeight.Bold) },
        text = { Text(text = result.message, color = FakeChatColors.TextSecondary) },
        confirmButton = {
            TextButton(onClick = onShare) {
                Text(text = "Share", color = FakeChatColors.Accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Close", color = FakeChatColors.TextSecondary)
            }
        }
    )
}
