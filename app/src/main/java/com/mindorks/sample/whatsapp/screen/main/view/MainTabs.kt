package com.mindorks.sample.whatsapp.screen.main.view

import androidx.compose.material.Tab
import androidx.compose.material.TabRow
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.mindorks.sample.whatsapp.ui.FakeChatColors

data class ScreenState(var state: Screen = Screen.CHATS) {

    enum class Screen(val title: String) {
        CHATS("Chats"),
        STATUS("Status"),
        CALLS("Calls")
    }
}

@Composable
fun TabsPanel(
    screenState: ScreenState,
    onNavigate: (ScreenState.Screen) -> Unit
) {
    val tabs = ScreenState.Screen.values()
    val selectedIndex = tabs.indexOf(screenState.state).coerceAtLeast(0)

    TabRow(
        selectedTabIndex = selectedIndex,
        backgroundColor = FakeChatColors.Header,
        contentColor = FakeChatColors.Accent
    ) {
        tabs.forEachIndexed { index, tab ->
            val selected = index == selectedIndex
            Tab(
                selected = selected,
                onClick = { onNavigate(tab) },
                text = {
                    Text(
                        text = tab.title.uppercase(),
                        color = if (selected) FakeChatColors.Accent else FakeChatColors.TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
        }
    }
}
