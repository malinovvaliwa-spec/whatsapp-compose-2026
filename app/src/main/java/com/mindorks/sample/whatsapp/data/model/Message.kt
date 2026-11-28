package com.mindorks.sample.whatsapp.data.model

enum class MessageType { TEXT, IMAGE }

/**
 * One bubble in the fake conversation.
 * [imageUri] is a file:// URI inside the app's private storage (never a remote URL).
 */
data class Message(
    val id: Long,
    val text: String,
    val imageUri: String? = null,
    val fromMe: Boolean,
    val timestamp: String,
    val type: MessageType = if (imageUri != null) MessageType.IMAGE else MessageType.TEXT
)

/** The fake contact shown in the chat header. An empty [status] hides the status line. */
data class ChatProfile(
    val name: String = "Contact",
    val status: String = "online",
    val avatarUri: String? = null
)
