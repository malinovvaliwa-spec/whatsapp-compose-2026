package com.mindorks.sample.whatsapp.util

import android.media.AudioManager
import android.media.ToneGenerator

/** Short "sent" / "received" beeps without shipping audio assets. */
class ChatSounds {

    private val tone: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 70)
    } catch (e: RuntimeException) {
        null
    }

    fun sent() {
        try {
            tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 90)
        } catch (e: RuntimeException) {
            // Sounds are best-effort.
        }
    }

    fun received() {
        try {
            tone?.startTone(ToneGenerator.TONE_PROP_BEEP2, 140)
        } catch (e: RuntimeException) {
            // Sounds are best-effort.
        }
    }

    fun release() {
        try {
            tone?.release()
        } catch (e: RuntimeException) {
            // ignore
        }
    }
}
