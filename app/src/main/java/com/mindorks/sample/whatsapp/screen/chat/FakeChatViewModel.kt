package com.mindorks.sample.whatsapp.screen.chat

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindorks.sample.whatsapp.data.local.FakeChatStore
import com.mindorks.sample.whatsapp.data.local.SavedChat
import com.mindorks.sample.whatsapp.data.model.ChatProfile
import com.mindorks.sample.whatsapp.data.model.Message
import com.mindorks.sample.whatsapp.data.model.MessageType
import com.mindorks.sample.whatsapp.util.ChatSounds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExportProgress(val title: String, val current: Int, val total: Int)

data class ExportResult(val uri: Uri, val mimeType: String, val message: String)

data class FakeChatUiState(
    val profile: ChatProfile = ChatProfile(),
    val messages: List<Message> = emptyList(),
    val clock: String = "12:00",
    val sendAsMe: Boolean = true,
    val capturing: Boolean = false,
    val replaying: Boolean = false,
    /** null = show all messages; otherwise show only the first N (replay / video). */
    val visibleCount: Int? = null,
    val exportProgress: ExportProgress? = null,
    val exportResult: ExportResult? = null,
    val showGuide: Boolean = false
) {
    val visibleMessages: List<Message>
        get() = visibleCount?.let { messages.take(it) } ?: messages

    /** Editor-only controls (input bar, menus, edit gestures) are hidden. */
    val editorHidden: Boolean
        get() = capturing || replaying
}

class FakeChatViewModel(application: Application) : AndroidViewModel(application) {

    private val store = FakeChatStore(application)
    private val sounds = ChatSounds()
    private val saveLock = Mutex()

    private val _state = MutableStateFlow(FakeChatUiState(clock = nowHHmm()))
    val state: StateFlow<FakeChatUiState> = _state.asStateFlow()

    private var seenGuide = false
    private var replayJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) { store.load() }
            if (saved != null) {
                seenGuide = saved.seenGuide
                _state.update { current ->
                    current.copy(
                        profile = saved.profile,
                        messages = saved.messages + current.messages,
                        clock = saved.clock ?: current.clock,
                        showGuide = !saved.seenGuide
                    )
                }
            } else {
                _state.update { it.copy(showGuide = true) }
            }
        }
    }

    // ---- Messages ----

    fun setSendAsMe(sendAsMe: Boolean) {
        _state.update { it.copy(sendAsMe = sendAsMe) }
    }

    fun sendText(text: String) {
        val body = text.trimEnd()
        if (body.isBlank()) return
        addMessage(body, null)
    }

    fun sendImage(imageUri: String, caption: String) {
        addMessage(caption.trim(), imageUri)
    }

    private fun addMessage(text: String, imageUri: String?) {
        val fromMe = _state.value.sendAsMe
        _state.update { s ->
            val id = maxOf(System.currentTimeMillis(), (s.messages.maxOfOrNull { it.id } ?: 0L) + 1L)
            val message = Message(
                id = id,
                text = text,
                imageUri = imageUri,
                fromMe = fromMe,
                timestamp = nowHHmm(),
                type = if (imageUri != null) MessageType.IMAGE else MessageType.TEXT
            )
            s.copy(messages = s.messages + message)
        }
        if (fromMe) sounds.sent() else sounds.received()
        persist()
    }

    /** Moves a bubble to the other side (You <-> Them). */
    fun flip(id: Long) {
        _state.update { s ->
            s.copy(messages = s.messages.map { if (it.id == id) it.copy(fromMe = !it.fromMe) else it })
        }
        persist()
    }

    fun clear() {
        replayJob?.cancel()
        _state.update { it.copy(messages = emptyList(), visibleCount = null) }
        persist()
    }

    // ---- Contact / clock ----

    fun updateProfile(name: String, status: String) {
        _state.update { it.copy(profile = it.profile.copy(name = name, status = status)) }
        persist()
    }

    fun setAvatar(avatarUri: String?) {
        _state.update { it.copy(profile = it.profile.copy(avatarUri = avatarUri)) }
        persist()
    }

    /** Contact chosen from the contact list: use its name (remote avatars are not loaded offline). */
    fun applyContact(name: String) {
        _state.update { it.copy(profile = it.profile.copy(name = name, avatarUri = null)) }
        persist()
    }

    fun setClock(clock: String) {
        val value = clock.trim()
        if (value.isEmpty()) return
        _state.update { it.copy(clock = value) }
        persist()
    }

    // ---- Guide ----

    fun setGuideVisible(visible: Boolean) {
        _state.update { it.copy(showGuide = visible) }
        if (!visible && !seenGuide) {
            seenGuide = true
            persist()
        }
    }

    // ---- Replay ----

    fun startReplay() {
        if (_state.value.messages.isEmpty()) return
        replayJob?.cancel()
        replayJob = viewModelScope.launch {
            try {
                _state.update { it.copy(replaying = true, visibleCount = 0) }
                val messages = _state.value.messages
                for (i in messages.indices) {
                    delay(if (i == 0) 800L else REPLAY_STEP_MS)
                    _state.update { it.copy(visibleCount = i + 1) }
                    if (messages[i].fromMe) sounds.sent() else sounds.received()
                }
                delay(1500L)
            } finally {
                _state.update { it.copy(replaying = false, visibleCount = null) }
            }
        }
    }

    fun stopReplay() {
        replayJob?.cancel()
        replayJob = null
    }

    // ---- Export state (driven by the UI, which owns the view to capture) ----

    fun setCapturing(capturing: Boolean) {
        _state.update { it.copy(capturing = capturing) }
    }

    fun setVisibleCount(count: Int?) {
        _state.update { it.copy(visibleCount = count) }
    }

    fun setExportProgress(progress: ExportProgress?) {
        _state.update { it.copy(exportProgress = progress) }
    }

    fun setExportResult(result: ExportResult?) {
        _state.update { it.copy(exportResult = result) }
    }

    fun playSoundFor(message: Message) {
        if (message.fromMe) sounds.sent() else sounds.received()
    }

    // ---- Persistence ----

    private fun persist() {
        viewModelScope.launch(Dispatchers.IO) {
            saveLock.withLock {
                val s = _state.value
                try {
                    store.save(SavedChat(s.profile, s.messages, s.clock, seenGuide))
                } catch (e: Exception) {
                    // Persistence is best-effort; the UI keeps working.
                }
            }
        }
    }

    override fun onCleared() {
        sounds.release()
        super.onCleared()
    }

    companion object {
        const val REPLAY_STEP_MS = 2000L

        fun nowHHmm(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }
}
