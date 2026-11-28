package com.mindorks.sample.whatsapp.data.local

import android.content.Context
import com.mindorks.sample.whatsapp.data.model.ChatProfile
import com.mindorks.sample.whatsapp.data.model.Message
import com.mindorks.sample.whatsapp.data.model.MessageType
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class SavedChat(
    val profile: ChatProfile,
    val messages: List<Message>,
    val clock: String?,
    val seenGuide: Boolean
)

/** Persists the conversation + contact profile as JSON in filesDir (offline, no extra deps). */
class FakeChatStore(context: Context) {

    private val file = File(context.filesDir, "fake_chat.json")

    fun load(): SavedChat? {
        if (!file.exists()) return null
        return try {
            val root = JSONObject(file.readText())
            val p = root.optJSONObject("profile")
            val profile = if (p == null) {
                ChatProfile()
            } else {
                ChatProfile(
                    name = p.optString("name", "Contact"),
                    status = p.optString("status", ""),
                    avatarUri = p.optString("avatarUri", "").ifEmpty { null }
                )
            }
            val array = root.optJSONArray("messages") ?: JSONArray()
            val messages = ArrayList<Message>(array.length())
            for (i in 0 until array.length()) {
                val m = array.getJSONObject(i)
                val image = m.optString("imageUri", "").ifEmpty { null }
                val type = try {
                    MessageType.valueOf(m.optString("type", ""))
                } catch (e: IllegalArgumentException) {
                    if (image != null) MessageType.IMAGE else MessageType.TEXT
                }
                messages.add(
                    Message(
                        id = m.getLong("id"),
                        text = m.optString("text", ""),
                        imageUri = image,
                        fromMe = m.optBoolean("fromMe", true),
                        timestamp = m.optString("timestamp", ""),
                        type = type
                    )
                )
            }
            SavedChat(
                profile = profile,
                messages = messages,
                clock = root.optString("clock", "").ifEmpty { null },
                seenGuide = root.optBoolean("seenGuide", false)
            )
        } catch (e: Exception) {
            null
        }
    }

    @Synchronized
    fun save(chat: SavedChat) {
        val root = JSONObject()
        root.put("profile", JSONObject().apply {
            put("name", chat.profile.name)
            put("status", chat.profile.status)
            put("avatarUri", chat.profile.avatarUri ?: "")
        })
        val array = JSONArray()
        chat.messages.forEach { m ->
            array.put(JSONObject().apply {
                put("id", m.id)
                put("text", m.text)
                put("imageUri", m.imageUri ?: "")
                put("fromMe", m.fromMe)
                put("timestamp", m.timestamp)
                put("type", m.type.name)
            })
        }
        root.put("messages", array)
        root.put("clock", chat.clock ?: "")
        root.put("seenGuide", chat.seenGuide)

        val text = root.toString()
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(file)) {
            file.writeText(text)
            tmp.delete()
        }
    }
}
