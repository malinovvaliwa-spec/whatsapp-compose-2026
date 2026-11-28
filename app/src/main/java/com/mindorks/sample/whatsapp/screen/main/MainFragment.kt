package com.mindorks.sample.whatsapp.screen.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.mindorks.sample.whatsapp.R
import com.mindorks.sample.whatsapp.data.model.User
import com.mindorks.sample.whatsapp.screen.main.view.MainViewModel
import com.mindorks.sample.whatsapp.screen.main.view.ScreenState
import com.mindorks.sample.whatsapp.screen.main.view.TabsPanel
import com.mindorks.sample.whatsapp.screen.main.view.call.CallsView
import com.mindorks.sample.whatsapp.screen.main.view.chats.ChatsView
import com.mindorks.sample.whatsapp.screen.main.view.status.StatusView
import com.mindorks.sample.whatsapp.ui.FakeChatColors
import com.mindorks.sample.whatsapp.ui.FakeChatTheme

/** Contact picker (kept from the original app). Picking a contact sets the editor's contact name. */
class MainFragment : Fragment() {

    private val viewModel by viewModels<MainViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                FakeChatTheme {
                    MainScreen()
                }
            }
        }
    }

    @Composable
    private fun MainScreen() {
        val screenState by viewModel.screenState.observeAsState(ScreenState(ScreenState.Screen.CHATS))

        Column(
            Modifier
                .fillMaxSize()
                .background(FakeChatColors.Background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FakeChatColors.Header)
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { findNavController().navigateUp() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = FakeChatColors.TextPrimary
                    )
                }
                Text(
                    text = "Choose a contact",
                    color = FakeChatColors.TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            TabsPanel(screenState) { viewModel.navigateTo(it) }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (screenState.state) {
                    ScreenState.Screen.CHATS -> ChatsView { user -> openChat(user) }
                    ScreenState.Screen.STATUS -> StatusView()
                    ScreenState.Screen.CALLS -> CallsView()
                }
            }
        }
    }

    private fun openChat(user: User) {
        val nav = findNavController()
        if (nav.currentDestination?.id == R.id.mainFragment) {
            nav.navigate(MainFragmentDirections.actionMainFragmentToChatFragment(user.name, user.imageUrl))
        }
    }
}
