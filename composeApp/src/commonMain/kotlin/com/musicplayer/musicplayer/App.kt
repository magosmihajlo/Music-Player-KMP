package com.musicplayer.musicplayer

import androidx.compose.runtime.*
import com.musicplayer.presentation.MusicPlayerViewModel
import com.musicplayer.ui.MusicPlayerScreen
import org.koin.compose.koinInject

@Composable
fun App() {

    val viewModel: MusicPlayerViewModel = koinInject()
    MusicPlayerScreen(viewModel)
}