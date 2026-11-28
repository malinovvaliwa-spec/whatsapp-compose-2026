package com.mindorks.sample.whatsapp.util

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Keeps chat images inside the app's private storage so they survive restarts
 * (content:// grants from pickers are temporary).
 */
object ImageStore {

    private fun dir(context: Context): File = File(context.filesDir, "images").apply { mkdirs() }

    fun newImageFile(context: Context): File =
        File(dir(context), "img_${System.currentTimeMillis()}_${(0..9999).random()}.jpg")

    fun fileProviderUri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)

    /** Copies [source] into app storage and returns a file:// URI string, or null on failure. */
    fun copyToInternal(context: Context, source: Uri): String? {
        return try {
            val target = newImageFile(context)
            val input = context.contentResolver.openInputStream(source) ?: return null
            input.use { stream -> target.outputStream().use { stream.copyTo(it) } }
            if (target.length() == 0L) {
                target.delete()
                null
            } else {
                Uri.fromFile(target).toString()
            }
        } catch (e: Exception) {
            null
        }
    }

    /** Returns an image URI from the clipboard, if there is one. */
    fun clipboardImage(context: Context): Uri? {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
        val clip = manager.primaryClip ?: return null
        for (i in 0 until clip.itemCount) {
            val uri = clip.getItemAt(i).uri ?: continue
            val type = try {
                context.contentResolver.getType(uri)
            } catch (e: Exception) {
                null
            } ?: clip.description.getMimeType(0)
            if (type != null && type.startsWith("image/")) return uri
        }
        return null
    }
}
