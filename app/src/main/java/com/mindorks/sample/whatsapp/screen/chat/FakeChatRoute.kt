package com.mindorks.sample.whatsapp.screen.chat

import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.mindorks.sample.whatsapp.screen.chat.ui.ChatMenuAction
import com.mindorks.sample.whatsapp.screen.chat.ui.ChatScreen
import com.mindorks.sample.whatsapp.screen.chat.ui.ClearChatDialog
import com.mindorks.sample.whatsapp.screen.chat.ui.ClockDialog
import com.mindorks.sample.whatsapp.screen.chat.ui.EditContactDialog
import com.mindorks.sample.whatsapp.screen.chat.ui.ExportProgressDialog
import com.mindorks.sample.whatsapp.screen.chat.ui.ExportResultDialog
import com.mindorks.sample.whatsapp.screen.chat.ui.HowToUseDialog
import com.mindorks.sample.whatsapp.util.ChatVideoEncoder
import com.mindorks.sample.whatsapp.util.ImageStore
import com.mindorks.sample.whatsapp.util.MediaSaver
import com.mindorks.sample.whatsapp.util.captureView
import com.mindorks.sample.whatsapp.util.shareMedia
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private const val VIDEO_FPS = 30
private const val VIDEO_WIDTH = 720
private const val VIDEO_HEIGHT = 1280

/** Wait for Compose to apply state changes and draw them. */
private suspend fun awaitFrames(count: Int) {
    repeat(count) { withFrameNanos { } }
}

/**
 * Stateful wrapper: owns the activity-result launchers, the coroutine scope and the
 * view used for screenshot / video capture. [ChatScreen] itself is stateless.
 */
@Composable
fun FakeChatRoute(viewModel: FakeChatViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    var draft by rememberSaveable { mutableStateOf("") }
    var pendingCameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    var showEditContact by rememberSaveable { mutableStateOf(false) }
    var showClock by rememberSaveable { mutableStateOf(false) }
    var showClear by rememberSaveable { mutableStateOf(false) }
    var exportJob by remember { mutableStateOf<Job?>(null) }

    val toast: (String) -> Unit = { text -> Toast.makeText(context, text, Toast.LENGTH_SHORT).show() }

    // ---- Images ----

    val sendImageFrom: (Uri) -> Unit = { uri ->
        val caption = draft.trim()
        scope.launch {
            val stored = withContext(Dispatchers.IO) { ImageStore.copyToInternal(context, uri) }
            if (stored == null) {
                toast("Couldn't load that image")
            } else {
                viewModel.sendImage(stored, caption)
                draft = ""
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) sendImageFrom(uri)
    }

    val avatarLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val stored = withContext(Dispatchers.IO) { ImageStore.copyToInternal(context, uri) }
                if (stored == null) toast("Couldn't load that image") else viewModel.setAvatar(stored)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val path = pendingCameraPath
        pendingCameraPath = null
        if (path != null) {
            val file = File(path)
            if (saved && file.exists() && file.length() > 0L) {
                viewModel.sendImage(Uri.fromFile(file).toString(), draft.trim())
                draft = ""
            } else {
                file.delete()
            }
        }
    }

    val openGallery: () -> Unit = {
        try {
            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } catch (e: ActivityNotFoundException) {
            toast("No gallery app found")
        }
    }

    val openCamera: () -> Unit = {
        val file = ImageStore.newImageFile(context)
        pendingCameraPath = file.absolutePath
        try {
            cameraLauncher.launch(ImageStore.fileProviderUri(context, file))
        } catch (e: ActivityNotFoundException) {
            pendingCameraPath = null
            toast("No camera app found")
        }
    }

    val pasteImage: () -> Unit = {
        val uri = ImageStore.clipboardImage(context)
        if (uri == null) toast("There's no image on the clipboard") else sendImageFrom(uri)
    }

    val pickAvatar: () -> Unit = {
        try {
            avatarLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } catch (e: ActivityNotFoundException) {
            toast("No gallery app found")
        }
    }

    // ---- Screenshot ----

    val takeScreenshot: () -> Unit = {
        if (exportJob?.isActive != true) {
            exportJob = scope.launch {
                viewModel.stopReplay()
                viewModel.setCapturing(true)
                try {
                    awaitFrames(3)
                    val bitmap = captureView(view)
                    viewModel.setCapturing(false)
                    val saved = withContext(Dispatchers.IO) { MediaSaver.savePng(context, bitmap) }
                    bitmap.recycle()
                    viewModel.setExportResult(
                        ExportResult(saved.uri, "image/png", "Screenshot saved to ${saved.location}")
                    )
                    toast("Screenshot saved")
                } catch (e: CancellationException) {
                    // Leaving the screen.
                } catch (e: Exception) {
                    toast("Screenshot failed: ${e.message}")
                } finally {
                    viewModel.setCapturing(false)
                }
            }
        }
    }

    // ---- Video ----

    val saveVideo: () -> Unit = saveVideo@{
        val total = state.messages.size
        if (total == 0) {
            toast("Add some messages first")
            return@saveVideo
        }
        if (exportJob?.isActive == true) return@saveVideo
        exportJob = scope.launch {
            val outFile = File(context.cacheDir, "fakechat_${System.currentTimeMillis()}.mp4")
            val messages = state.messages
            var encoder: ChatVideoEncoder? = null
            viewModel.stopReplay()
            viewModel.setCapturing(true)
            viewModel.setVisibleCount(0)
            viewModel.setExportProgress(ExportProgress("Saving video", 0, total))
            try {
                val created = try {
                    withContext(Dispatchers.Default) {
                        ChatVideoEncoder(outFile, VIDEO_WIDTH, VIDEO_HEIGHT, VIDEO_FPS)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
                if (created == null) {
                    toast("Video export isn't supported on this device (no H.264 encoder)")
                } else {
                    encoder = created
                    for (shown in 0..total) {
                        viewModel.setVisibleCount(shown)
                        awaitFrames(3)
                        delay(150L) // let Coil finish decoding image bubbles
                        awaitFrames(1)
                        val frame = captureView(view)
                        if (shown > 0) viewModel.playSoundFor(messages[shown - 1])
                        val frames = if (shown == 0) VIDEO_FPS else VIDEO_FPS * 2
                        withContext(Dispatchers.Default) { created.addStill(frame, frames) }
                        frame.recycle()
                        viewModel.setExportProgress(ExportProgress("Saving video", shown, total))
                    }
                    withContext(Dispatchers.Default) {
                        created.finish()
                        created.release()
                    }
                    val saved = withContext(Dispatchers.IO) { MediaSaver.saveVideo(context, outFile) }
                    viewModel.setExportResult(
                        ExportResult(saved.uri, "video/mp4", "Video saved to ${saved.location}")
                    )
                    toast("Video saved")
                }
            } catch (e: CancellationException) {
                toast("Video export cancelled")
            } catch (e: Exception) {
                toast("Video export failed: ${e.message}")
            } finally {
                encoder?.release()
                outFile.delete()
                viewModel.setExportProgress(null)
                viewModel.setVisibleCount(null)
                viewModel.setCapturing(false)
            }
        }
    }

    // ---- Menu ----

    val onMenuAction: (ChatMenuAction) -> Unit = { action ->
        when (action) {
            ChatMenuAction.SCREENSHOT -> takeScreenshot()
            ChatMenuAction.VIDEO -> saveVideo()
            ChatMenuAction.REPLAY -> {
                if (state.messages.isEmpty()) toast("Add some messages first") else viewModel.startReplay()
            }
            ChatMenuAction.EDIT_CONTACT -> showEditContact = true
            ChatMenuAction.CLEAR -> showClear = true
            ChatMenuAction.HOW_TO -> viewModel.setGuideVisible(true)
        }
    }

    BackHandler(enabled = state.replaying) { viewModel.stopReplay() }

    ChatScreen(
        state = state,
        draft = draft,
        onDraftChange = { draft = it },
        onBack = onBack,
        onSend = {
            if (draft.isNotBlank()) {
                viewModel.sendText(draft)
                draft = ""
            }
        },
        onSendAsChange = { viewModel.setSendAsMe(it) },
        onFlip = { viewModel.flip(it) },
        onEditContact = { showEditContact = true },
        onClockClick = { showClock = true },
        onGallery = openGallery,
        onCamera = openCamera,
        onPaste = pasteImage,
        onMenuAction = onMenuAction,
        onStopReplay = { viewModel.stopReplay() }
    )

    // ---- Dialogs (separate windows: never part of a capture) ----

    if (showEditContact) {
        EditContactDialog(
            profile = state.profile,
            onPickAvatar = pickAvatar,
            onRemoveAvatar = { viewModel.setAvatar(null) },
            onDismiss = { showEditContact = false },
            onSave = { name, status ->
                viewModel.updateProfile(name, status)
                showEditContact = false
            }
        )
    }

    if (showClock) {
        ClockDialog(
            clock = state.clock,
            onDismiss = { showClock = false },
            onSave = {
                viewModel.setClock(it)
                showClock = false
            }
        )
    }

    if (showClear) {
        ClearChatDialog(
            onDismiss = { showClear = false },
            onConfirm = {
                viewModel.clear()
                showClear = false
            }
        )
    }

    if (state.showGuide && !state.capturing) {
        HowToUseDialog(onDismiss = { viewModel.setGuideVisible(false) })
    }

    state.exportProgress?.let { progress ->
        ExportProgressDialog(progress = progress, onCancel = { exportJob?.cancel() })
    }

    state.exportResult?.let { result ->
        if (state.exportProgress == null && !state.capturing) {
            ExportResultDialog(
                result = result,
                onShare = {
                    viewModel.setExportResult(null)
                    try {
                        shareMedia(context, result.uri, result.mimeType)
                    } catch (e: ActivityNotFoundException) {
                        toast("No app available to share with")
                    }
                },
                onDismiss = { viewModel.setExportResult(null) }
            )
        }
    }
}
