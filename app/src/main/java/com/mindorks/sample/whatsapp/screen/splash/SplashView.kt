package com.mindorks.sample.whatsapp.screen.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.mindorks.sample.whatsapp.R
import com.mindorks.sample.whatsapp.ui.FakeChatColors
import kotlinx.coroutines.delay

private const val DELAY: Long = 2000

/** Kept in the nav graph (no longer the start destination). */
@Composable
fun SplashView(modifier: Modifier = Modifier, loadNextScreen: () -> Unit) {
    val currentLoadNextScreen by rememberUpdatedState(loadNextScreen)
    LaunchedEffect(Unit) {
        delay(DELAY)
        currentLoadNextScreen()
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FakeChatColors.Background),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_whatsapp_logo),
            contentDescription = "WhatsApp",
            tint = Color.Unspecified,
            modifier = Modifier.size(96.dp)
        )
    }
}
