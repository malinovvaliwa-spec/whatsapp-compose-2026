package com.mindorks.sample.whatsapp.ui

import androidx.compose.ui.graphics.Color

// WhatsApp brand palette (light + dark), used by WhatsAppTheme.
// Dark values sampled from a real WhatsApp Android screenshot (Nov 2026).
val WhatsAppGreen = Color(0xFF1DAA61)              // light accent
val WhatsAppGreenDark = Color(0xFF21C063)          // dark accent
val WhatsAppTeal = Color(0xFF21C063)               // FAB, badges, rings
val WhatsAppDarkBg = Color(0xFF0A1014)             // header, list, bottom nav (one flat color)
val WhatsAppDarkSurface = Color(0xFF1D2428)        // menus / dialogs
val WhatsAppDarkOutgoing = Color(0xFF144D37)
val WhatsAppDarkText = Color(0xFFF2F6F8)
val WhatsAppDarkTextSecondary = Color(0xFF8B9196)
val WhatsAppLightBg = Color(0xFFFFFFFF)
val WhatsAppLightSurface = Color(0xFFFFFFFF)
val WhatsAppLightOutgoing = Color(0xFFD9FDD3)
val WhatsAppLightIncoming = Color(0xFFFFFFFF)
val WhatsAppLightText = Color(0xFF0A1014)
val WhatsAppLightTextSecondary = Color(0xFF5E6468)
val WhatsAppBlue = Color(0xFF53BDEB)               // read ticks
val WhatsAppRed = Color(0xFFF15C6D)

/** WhatsApp Android dark theme used by the Fake Chat editor (always dark). */
object FakeChatColors {
    val Background = Color(0xFF0A1014)      // wallpaper base, list, composer area
    val Header = Color(0xFF0A1014)          // home header / tabs (flat, no slate)
    val ChatHeader = Color(0xFF0A1014)      // chat header + status bar
    val Menu = Color(0xFF1D2428)            // popup / overflow menus
    val Outgoing = Color(0xFF144D37)
    val Incoming = Color(0xFF1D2428)
    val TextPrimary = Color(0xFFF2F6F8)
    val TextSecondary = Color(0xFF8B9196)
    val OutgoingMeta = Color(0xFFA6C2B5)
    val ReadTick = Color(0xFF53BDEB)
    val Accent = Color(0xFF21C063)          // FAB, mic/send, unread time + badge
    val OnAccent = Color(0xFF0A1014)        // icon/text on Accent
    val InputBackground = Color(0xFF23282C) // input pill (same as search pill)
    val Chip = Color(0xFF1D2428)            // date chip / system bubble
    val Divider = Color(0xFF1A2024)
}
