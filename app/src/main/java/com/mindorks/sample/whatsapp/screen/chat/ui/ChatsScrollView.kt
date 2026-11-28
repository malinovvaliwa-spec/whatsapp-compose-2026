package com.mindorks.sample.whatsapp.screen.chat.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindorks.sample.whatsapp.data.model.Message
import com.mindorks.sample.whatsapp.ui.FakeChatColors
import com.mindorks.sample.whatsapp.util.ImageLoader
import com.mindorks.sample.whatsapp.util.imageModel

private val TailWidth = 8.dp
private val ImageWidth = 220.dp

/** Scrolling list of bubbles with a centered "Today" chip on top. */
@Composable
fun MessageList(
    messages: List<Message>,
    interactive: Boolean,
    instantScroll: Boolean,
    onFlip: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    // Item 0 is the "Today" chip, so the last message is at index messages.size.
    LaunchedEffect(messages.size, messages.lastOrNull()?.id) {
        if (messages.isNotEmpty()) {
            if (instantScroll) {
                listState.scrollToItem(messages.size)
            } else {
                listState.animateScrollToItem(messages.size)
            }
        }
    }

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .background(FakeChatColors.Background)
    ) {
        val maxBubbleWidth = maxWidth * 0.78f
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
        ) {
            item(key = "today") { TodayChip() }
            if (messages.isEmpty() && interactive) {
                item(key = "empty") { EmptyHint() }
            }
            itemsIndexed(messages, key = { _, m -> m.id }) { index, message ->
                val firstInGroup = index == 0 || messages[index - 1].fromMe != message.fromMe
                MessageBubble(
                    message = message,
                    showTail = firstInGroup,
                    maxWidth = maxBubbleWidth,
                    interactive = interactive,
                    onFlip = onFlip
                )
            }
        }
    }
}

@Composable
private fun TodayChip() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Today",
            color = FakeChatColors.TextSecondary,
            fontSize = 12.5.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(FakeChatColors.Chip)
                .padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun EmptyHint() {
    Text(
        text = "No messages yet. Type below to start the conversation.\nDouble-tap a bubble to move it to the other side.",
        color = FakeChatColors.TextSecondary,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 24.dp)
    )
}

@Composable
fun MessageBubble(
    message: Message,
    showTail: Boolean,
    maxWidth: Dp,
    interactive: Boolean,
    onFlip: (Long) -> Unit
) {
    val mine = message.fromMe
    val color = if (mine) FakeChatColors.Outgoing else FakeChatColors.Incoming
    val shape = RoundedCornerShape(
        topStart = if (!mine && showTail) 0.dp else 12.dp,
        topEnd = if (mine && showTail) 0.dp else 12.dp,
        bottomEnd = 12.dp,
        bottomStart = 12.dp
    )
    val currentOnFlip by rememberUpdatedState(onFlip)
    val gestures = if (interactive) {
        Modifier.pointerInput(message.id) {
            detectTapGestures(onDoubleTap = { currentOnFlip(message.id) })
        }
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (showTail) 6.dp else 2.dp),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
    ) {
        if (!mine) {
            if (showTail) BubbleTail(color, pointsLeft = true) else Spacer(Modifier.width(TailWidth))
        }
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .then(gestures)
                .clip(shape)
                .background(color)
        ) {
            if (message.imageUri != null) ImageContent(message) else TextContent(message)
        }
        if (mine) {
            if (showTail) BubbleTail(color, pointsLeft = false) else Spacer(Modifier.width(TailWidth))
        }
    }
}

/** Small triangle that makes the sharp corner point at the sender. */
@Composable
private fun BubbleTail(color: Color, pointsLeft: Boolean) {
    Canvas(Modifier.size(TailWidth, 10.dp)) {
        val path = Path().apply {
            if (pointsLeft) {
                moveTo(size.width, 0f)
                lineTo(0f, 0f)
                lineTo(size.width, size.height)
            } else {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(0f, size.height)
            }
            close()
        }
        drawPath(path, color)
    }
}

@Composable
private fun TextContent(message: Message) {
    BubbleLayout(
        modifier = Modifier.padding(start = 9.dp, end = 7.dp, top = 6.dp, bottom = 5.dp),
        text = {
            Text(
                text = message.text,
                color = FakeChatColors.TextPrimary,
                fontSize = 15.5.sp,
                lineHeight = 20.sp
            )
        },
        meta = { MessageMeta(message) }
    )
}

@Composable
private fun ImageContent(message: Message) {
    Column(
        Modifier
            .padding(3.dp)
            .width(ImageWidth)
    ) {
        Box {
            ImageLoader(
                model = imageModel(message.imageUri),
                contentDescription = "Image",
                modifier = Modifier
                    .width(ImageWidth)
                    .heightIn(min = 120.dp, max = 300.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            if (message.text.isBlank()) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    MessageMeta(message, overImage = true)
                }
            }
        }
        if (message.text.isNotBlank()) {
            BubbleLayout(
                modifier = Modifier.padding(start = 6.dp, end = 4.dp, top = 5.dp, bottom = 2.dp),
                text = {
                    Text(
                        text = message.text,
                        color = FakeChatColors.TextPrimary,
                        fontSize = 15.5.sp,
                        lineHeight = 20.sp
                    )
                },
                meta = { MessageMeta(message) }
            )
        }
    }
}

/** HH:mm timestamp, plus a blue double tick for outgoing messages. */
@Composable
private fun MessageMeta(message: Message, overImage: Boolean = false) {
    val timeColor = when {
        overImage -> Color.White
        message.fromMe -> FakeChatColors.OutgoingMeta
        else -> FakeChatColors.TextSecondary
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = message.timestamp, color = timeColor, fontSize = 11.sp)
        if (message.fromMe) {
            Spacer(Modifier.width(3.dp))
            Icon(
                imageVector = Icons.Filled.DoneAll,
                contentDescription = "Read",
                tint = FakeChatColors.ReadTick,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/**
 * Places the timestamp inline after short text, or bottom-right on its own line
 * when the text is too wide (like WhatsApp).
 */
@Composable
private fun BubbleLayout(
    modifier: Modifier = Modifier,
    text: @Composable () -> Unit,
    meta: @Composable () -> Unit
) {
    Layout(
        content = {
            text()
            meta()
        },
        modifier = modifier
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val textPlaceable = measurables[0].measure(loose)
        val metaPlaceable = measurables[1].measure(loose)
        val gap = 8.dp.roundToPx()
        val inlineWidth = textPlaceable.width + gap + metaPlaceable.width
        val inline = inlineWidth <= constraints.maxWidth
        val width = (if (inline) inlineWidth else maxOf(textPlaceable.width, metaPlaceable.width))
            .coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = if (inline) {
            maxOf(textPlaceable.height, metaPlaceable.height)
        } else {
            textPlaceable.height + metaPlaceable.height
        }
        layout(width, height) {
            textPlaceable.placeRelative(0, 0)
            metaPlaceable.placeRelative(width - metaPlaceable.width, height - metaPlaceable.height)
        }
    }
}
