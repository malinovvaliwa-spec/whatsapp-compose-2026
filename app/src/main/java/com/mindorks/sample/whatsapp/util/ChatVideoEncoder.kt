package com.mindorks.sample.whatsapp.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.media.Image
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.File
import kotlin.math.min

/**
 * Encodes still frames into an H.264 MP4 (ByteBuffer/Image input mode, no Surface).
 * Each still is letterboxed into [width]x[height], converted ARGB -> YUV420 once,
 * then queued [frameCount] times with presentationTimeUs = frameIndex * 1_000_000 / fps.
 *
 * Throws from the constructor if no H.264 encoder is available.
 * Call [finish] then [release]; [release] is idempotent.
 */
class ChatVideoEncoder(
    outputFile: File,
    private val width: Int,
    private val height: Int,
    private val fps: Int
) {
    private val codec: MediaCodec
    private val muxer: MediaMuxer
    private val bufferInfo = MediaCodec.BufferInfo()
    private var trackIndex = -1
    private var muxerStarted = false
    private var released = false
    private var frameIndex = 0L

    private val frameBitmap: Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    private val frameCanvas = Canvas(frameBitmap)
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val pixels = IntArray(width * height)
    private val yPlane = ByteArray(width * height)
    private val uPlane = ByteArray((width / 2) * (height / 2))
    private val vPlane = ByteArray((width / 2) * (height / 2))

    init {
        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
            setInteger(MediaFormat.KEY_BIT_RATE, 4_000_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()
        } catch (e: Exception) {
            codec.release()
            frameBitmap.recycle()
            throw e
        }
        muxer = try {
            MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        } catch (e: Exception) {
            try { codec.stop() } catch (ignored: Exception) { }
            codec.release()
            frameBitmap.recycle()
            throw e
        }
    }

    /** Shows [frame] for [frameCount] frames. */
    fun addStill(frame: Bitmap, frameCount: Int) {
        frameCanvas.drawColor(BACKGROUND)
        val scale = min(width.toFloat() / frame.width, height.toFloat() / frame.height)
        val drawWidth = frame.width * scale
        val drawHeight = frame.height * scale
        val left = (width - drawWidth) / 2f
        val top = (height - drawHeight) / 2f
        frameCanvas.drawBitmap(frame, null, RectF(left, top, left + drawWidth, top + drawHeight), paint)
        frameBitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        convertToYuv()
        repeat(frameCount) {
            queueFrame()
            drain(endOfStream = false)
        }
    }

    fun finish() {
        val index = dequeueInput()
        codec.queueInputBuffer(index, 0, 0, frameIndex * 1_000_000L / fps, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
        drain(endOfStream = true)
        if (!muxerStarted) throw IllegalStateException("The encoder produced no output")
    }

    fun release() {
        if (released) return
        released = true
        try { codec.stop() } catch (ignored: Exception) { }
        try { codec.release() } catch (ignored: Exception) { }
        if (muxerStarted) {
            try { muxer.stop() } catch (ignored: Exception) { }
        }
        try { muxer.release() } catch (ignored: Exception) { }
        frameBitmap.recycle()
    }

    private fun convertToYuv() {
        val halfWidth = width / 2
        var index = 0
        for (row in 0 until height) {
            for (col in 0 until width) {
                val c = pixels[index]
                val r = (c shr 16) and 0xff
                val g = (c shr 8) and 0xff
                val b = c and 0xff
                yPlane[index] = ((((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255)).toByte()
                if ((row and 1) == 0 && (col and 1) == 0) {
                    val ci = (row shr 1) * halfWidth + (col shr 1)
                    uPlane[ci] = ((((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255)).toByte()
                    vPlane[ci] = ((((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255)).toByte()
                }
                index++
            }
        }
    }

    private fun queueFrame() {
        val index = dequeueInput()
        val image = codec.getInputImage(index) ?: throw IllegalStateException("Encoder input image unavailable")
        val planes = image.planes
        copyPlane(yPlane, width, height, planes[0])
        copyPlane(uPlane, width / 2, height / 2, planes[1])
        copyPlane(vPlane, width / 2, height / 2, planes[2])
        val presentationTimeUs = frameIndex * 1_000_000L / fps
        codec.queueInputBuffer(index, 0, width * height * 3 / 2, presentationTimeUs, 0)
        frameIndex++
    }

    private fun dequeueInput(): Int {
        var attempts = 0
        while (true) {
            val index = codec.dequeueInputBuffer(10_000)
            if (index >= 0) return index
            drain(endOfStream = false)
            attempts++
            if (attempts > 500) throw IllegalStateException("Encoder input timed out")
        }
    }

    private fun copyPlane(src: ByteArray, planeWidth: Int, planeHeight: Int, plane: Image.Plane) {
        val buffer = plane.buffer
        val rowStride = plane.rowStride
        val pixelStride = plane.pixelStride
        if (pixelStride == 1 && rowStride == planeWidth) {
            buffer.position(0)
            buffer.put(src, 0, planeWidth * planeHeight)
            return
        }
        for (row in 0 until planeHeight) {
            val base = row * rowStride
            val srcOffset = row * planeWidth
            if (pixelStride == 1) {
                buffer.position(base)
                buffer.put(src, srcOffset, planeWidth)
            } else {
                var out = base
                for (col in 0 until planeWidth) {
                    buffer.put(out, src[srcOffset + col])
                    out += pixelStride
                }
            }
        }
    }

    private fun drain(endOfStream: Boolean) {
        var idleTries = 0
        while (true) {
            val index = codec.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000L else 0L)
            when {
                index == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream) return
                    idleTries++
                    if (idleTries > 300) return
                }
                index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    if (!muxerStarted) {
                        trackIndex = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        muxerStarted = true
                    }
                }
                index >= 0 -> {
                    val data = codec.getOutputBuffer(index) ?: throw IllegalStateException("Null encoder output buffer")
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                        bufferInfo.size = 0
                    }
                    if (bufferInfo.size > 0 && muxerStarted) {
                        data.position(bufferInfo.offset)
                        data.limit(bufferInfo.offset + bufferInfo.size)
                        muxer.writeSampleData(trackIndex, data, bufferInfo)
                    }
                    codec.releaseOutputBuffer(index, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return
                }
                else -> {
                    // INFO_OUTPUT_BUFFERS_CHANGED (deprecated) - nothing to do.
                }
            }
        }
    }

    private companion object {
        const val BACKGROUND = 0xFF0B141A.toInt()
    }
}
