package com.mindorks.sample.whatsapp.screen.main.view.call

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindorks.sample.whatsapp.R
import com.mindorks.sample.whatsapp.data.model.Call
import com.mindorks.sample.whatsapp.ui.FakeChatColors
import com.mindorks.sample.whatsapp.ui.WhatsAppRed
import com.mindorks.sample.whatsapp.util.Avatar

@Composable
fun CallItem(call: Call) {
    val missed = call.voiceStatus == R.drawable.ic_down_missed

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(name = call.name, model = null, size = 48.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = call.name,
                color = if (missed) WhatsAppRed else FakeChatColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = call.voiceStatus),
                    contentDescription = if (missed) "Missed" else "Incoming",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(text = call.time, color = FakeChatColors.TextSecondary, fontSize = 13.sp)
            }
        }
        Icon(
            imageVector = Icons.Filled.Call,
            contentDescription = "Voice call",
            tint = FakeChatColors.Accent
        )
    }
}
