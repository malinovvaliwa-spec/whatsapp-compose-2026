package com.mindorks.sample.whatsapp.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorPalette = darkColors(
    primary = WhatsAppGreenDark,
    primaryVariant = WhatsAppGreenDark,
    secondary = WhatsAppTeal,
    background = WhatsAppDarkBg,
    surface = WhatsAppDarkSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = WhatsAppDarkText,
    onSurface = WhatsAppDarkText
)

private val LightColorPalette = lightColors(
    primary = WhatsAppGreen,
    primaryVariant = WhatsAppGreen,
    secondary = WhatsAppTeal,
    background = WhatsAppLightBg,
    surface = WhatsAppLightSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = WhatsAppLightText,
    onSurface = WhatsAppLightText
)

@Composable
fun WhatsAppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkColorPalette else LightColorPalette
    MaterialTheme(
        colors = colors,
        typography = typography,
        shapes = shapes,
        content = content
    )
}