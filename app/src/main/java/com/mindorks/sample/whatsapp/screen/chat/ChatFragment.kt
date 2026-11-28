package com.mindorks.sample.whatsapp.screen.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.mindorks.sample.whatsapp.R
import com.mindorks.sample.whatsapp.ui.FakeChatTheme

/** Hosts the Fake Chat editor. This is the navigation start destination. */
class ChatFragment : Fragment() {

    private val viewModel by activityViewModels<FakeChatViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val userName = arguments?.getString("userName")
        if (savedInstanceState == null && !userName.isNullOrBlank()) {
            viewModel.applyContact(userName)
        }

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                FakeChatTheme {
                    FakeChatRoute(
                        viewModel = viewModel,
                        onBack = { openContacts() }
                    )
                }
            }
        }
    }

    private fun openContacts() {
        val nav = findNavController()
        if (nav.currentDestination?.id == R.id.chatFragment) {
            nav.navigate(R.id.action_chatFragment_to_mainFragment)
        }
    }
}
