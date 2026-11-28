package com.mindorks.sample.whatsapp.util

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest

/** Converts a stored URI string (file:// or content://) into a Coil model. */
fun imageModel(uri: String?): Any? = uri?.let { Uri.parse(it) }

/**
 * Coil image. Hardware bitmaps are disabled so the image can be drawn into
 * a software Canvas for screenshots and video frames.
 */
@Composable
fun ImageLoader(
    model: Any?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(model)
            .allowHardware(false)
            .build(),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier
    )
}

private val AvatarPalette = listOf(
    Color(0xFF6A7175), Color(0xFF00A884), Color(0xFF53BDEB), Color(0xFFA791FF),
    Color(0xFFFC9775), Color(0xFF02A698), Color(0xFFFFBC38)
)

private fun avatarColor(name: String): Color =
    AvatarPalette[(name.hashCode() and Int.MAX_VALUE) % AvatarPalette.size]

private fun initials(name: String): String =
    name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.substring(0, 1).uppercase() }
        .ifEmpty { "?" }

/** Circular avatar: coloured initials placeholder, image on top when available. */
@Composable
fun Avatar(name: String, model: Any?, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(avatarColor(name)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials(name),
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = (size.value * 0.4f).sp
        )
        if (model != null) {
            ImageLoader(model = model, modifier = Modifier.matchParentSize(), contentDescription = name)
        }
    }
}
