package com.mindorks.sample.whatsapp.ui

import androidx.compose.ui.graphics.Color

// WhatsApp brand palette (light + dark), used by WhatsAppTheme.
// Values match the WhatsApp 2025 Android UI.
val WhatsAppGreen = Color(0xFF008069)              // light accent
val WhatsAppGreenDark = Color(0xFF21C063)          // dark accent
val WhatsAppTeal = Color(0xFF25D366)               // brand green (FAB, badges, rings)
val WhatsAppDarkBg = Color(0xFF111B21)             // dark home header + list background
val WhatsAppDarkSurface = Color(0xFF202C33)        // dark menus / dialogs
val WhatsAppDarkOutgoing = Color(0xFF005C4B)
val WhatsAppDarkText = Color(0xFFE9EDEF)
val WhatsAppDarkTextSecondary = Color(0xFF8696A0)
val WhatsAppLightBg = Color(0xFFFFFFFF)            // light home header + list background
val WhatsAppLightSurface = Color(0xFFFFFFFF)       // light menus / dialogs
val WhatsAppLightOutgoing = Color(0xFFD9FDD3)
val WhatsAppLightIncoming = Color(0xFFFFFFFF)
val WhatsAppLightText = Color(0xFF111B21)
val WhatsAppLightTextSecondary = Color(0xFF667781)
val WhatsAppBlue = Color(0xFF53BDEB)               // read ticks
val WhatsAppRed = Color(0xFFF15C6D)

/** WhatsApp Android dark theme used by the Fake Chat editor (always dark). */
object FakeChatColors {
    val Background = Color(0xFF0B141A)      // chat wallpaper
    val Header = Color(0xFF111B21)          // home header / tabs (blends with home list)
    val ChatHeader = Color(0xFF202C33)      // chat screen header + status bar + menus
    val Outgoing = Color(0xFF005C4B)
    val Incoming = Color(0xFF202C33)
    val TextPrimary = Color(0xFFE9EDEF)
    val TextSecondary = Color(0xFF8696A0)
    val OutgoingMeta = Color(0xFF99BEB7)
    val ReadTick = Color(0xFF53BDEB)
    val Accent = Color(0xFF21C063)
    val InputBackground = Color(0xFF2A3942) // composer input pill
    val Chip = Color(0xFF182229)            // date chip / system bubble
    val Divider = Color(0xFF222D34)
}
