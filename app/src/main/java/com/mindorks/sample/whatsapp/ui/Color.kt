package com.mindorks.sample.whatsapp.ui

import androidx.compose.ui.graphics.Color

// WhatsApp brand palette (light + dark), used by WhatsAppTheme.
// Post-2024 redesign values (Android).
val WhatsAppGreen = Color(0xFF1DAA61)              // light accent (2024 redesign)
val WhatsAppGreenDark = Color(0xFF21C063)          // dark accent (2024 redesign)
val WhatsAppTeal = Color(0xFF25D366)               // brand green (FAB, badges, rings)
val WhatsAppDarkBg = Color(0xFF0B141A)             // dark background (darker 2024 dark mode)
val WhatsAppDarkSurface = Color(0xFF233138)        // dark menus / dialogs
val WhatsAppDarkOutgoing = Color(0xFF005C4B)
val WhatsAppDarkText = Color(0xFFE9EDEF)
val WhatsAppDarkTextSecondary = Color(0xFF8696A0)
val WhatsAppLightBg = Color(0xFFFFFFFF)
val WhatsAppLightSurface = Color(0xFFFFFFFF)
val WhatsAppLightOutgoing = Color(0xFFD9FDD3)
val WhatsAppLightIncoming = Color(0xFFFFFFFF)
val WhatsAppLightText = Color(0xFF111B21)
val WhatsAppLightTextSecondary = Color(0xFF667781)
val WhatsAppBlue = Color(0xFF53BDEB)               // read ticks
val WhatsAppRed = Color(0xFFF15C6D)

/** WhatsApp Android dark theme (post-2024 redesign) used by the Fake Chat editor. */
object FakeChatColors {
    val Background = Color(0xFF0B141A)      // chat wallpaper base + composer area
    val Header = Color(0xFF0B141A)          // home header / tabs
    val ChatHeader = Color(0xFF0B141A)      // chat screen header + status bar
    val Menu = Color(0xFF233138)            // popup / overflow menus
    val Outgoing = Color(0xFF005C4B)
    val Incoming = Color(0xFF1F2C34)
    val TextPrimary = Color(0xFFE9EDEF)
    val TextSecondary = Color(0xFF8696A0)
    val OutgoingMeta = Color(0xFF99BEB7)
    val ReadTick = Color(0xFF53BDEB)
    val Accent = Color(0xFF21C063)          // mic/send button, unread, active tab
    val OnAccent = Color(0xFF0B141A)        // icon/text on Accent
    val InputBackground = Color(0xFF1F2C34) // composer input pill
    val Chip = Color(0xFF182229)            // date chip / system bubble
    val Divider = Color(0xFF222D34)
}
