package com.mindorks.sample.whatsapp.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SavedMedia(val uri: Uri, val location: String)

/**
 * Saves exports to the shared gallery:
 *  API >= 29: MediaStore  Pictures/FakeChat  and  Movies/FakeChat
 *  API <  29: getExternalFilesDir(...)/FakeChat, shared through FileProvider
 */
object MediaSaver {

    private const val FOLDER = "FakeChat"

    private fun stamp(): String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())

    fun savePng(context: Context, bitmap: Bitmap): SavedMedia {
        val name = "FakeChat_${stamp()}.png"
        return save(context, name, "image/png", isVideo = false) { out ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) throw IOException("PNG encoding failed")
        }
    }

    fun saveVideo(context: Context, source: File): SavedMedia {
        val name = "FakeChat_${stamp()}.mp4"
        return save(context, name, "video/mp4", isVideo = true) { out ->
            source.inputStream().use { input: InputStream -> input.copyTo(out) }
        }
    }

    private fun save(
        context: Context,
        name: String,
        mime: String,
        isVideo: Boolean,
        write: (java.io.OutputStream) -> Unit
    ): SavedMedia {
        val directory = if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val collection = if (isVideo) {
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            }
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(MediaStore.MediaColumns.RELATIVE_PATH, "$directory/$FOLDER")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = resolver.insert(collection, values) ?: throw IOException("Couldn't create a MediaStore entry")
            try {
                val out = resolver.openOutputStream(uri) ?: throw IOException("Couldn't open output stream")
                out.use { write(it) }
                val done = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
                resolver.update(uri, done, null, null)
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            }
            return SavedMedia(uri, "$directory/$FOLDER")
        } else {
            val base = context.getExternalFilesDir(directory) ?: File(context.filesDir, directory)
            val dir = File(base, FOLDER).apply { mkdirs() }
            val file = File(dir, name)
            file.outputStream().use { write(it) }
            val uri = ImageStore.fileProviderUri(context, file)
            return SavedMedia(uri, file.absolutePath)
        }
    }
}
