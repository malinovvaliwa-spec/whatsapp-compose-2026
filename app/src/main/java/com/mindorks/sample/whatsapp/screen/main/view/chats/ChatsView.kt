package com.mindorks.sample.whatsapp.screen.main.view.chats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindorks.sample.whatsapp.data.local.chatsList
import com.mindorks.sample.whatsapp.data.model.User
import com.mindorks.sample.whatsapp.ui.FakeChatColors

@Composable
fun ChatsView(loadNextScreen: (User) -> Unit) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(FakeChatColors.Background)
    ) {
        items(chatsList) { chat ->
            ChatsItemView(chat, loadNextScreen)
            Divider(color = FakeChatColors.Divider, startIndent = 78.dp)
        }
    }
}
