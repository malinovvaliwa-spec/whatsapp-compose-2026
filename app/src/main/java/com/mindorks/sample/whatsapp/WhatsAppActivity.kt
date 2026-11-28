package com.mindorks.sample.whatsapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class WhatsAppActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Match the WhatsApp dark chrome.
        @Suppress("DEPRECATION")
        window.statusBarColor = 0xFF1F2C34.toInt()
        @Suppress("DEPRECATION")
        window.navigationBarColor = 0xFF0B141A.toInt()
        setContentView(R.layout.activity_whatsapp)
    }
}
