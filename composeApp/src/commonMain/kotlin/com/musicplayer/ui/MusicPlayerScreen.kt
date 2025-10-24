package com.musicplayer.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.musicplayer.presentation.MusicPlayerIntent
import com.musicplayer.presentation.MusicPlayerViewModel
import com.musicplayer.ui.components.ErrorBanner
import com.musicplayer.ui.components.PlayerControls
import com.musicplayer.ui.components.TrackList

@Composable
fun MusicPlayerScreen(viewModel: MusicPlayerViewModel) {
    val state by viewModel.state.collectAsState()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.onCleared()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0F0F0F)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1A1A1A),
                            Color(0xFF0F0F0F)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text(
                    text = "Music Player",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Your personal soundtrack",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF808080),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            AnimatedVisibility(
                visible = state.error != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                state.error?.let { error ->
                    ErrorBanner(
                        error = error,
                        onDismiss = {
                            viewModel.processIntent(MusicPlayerIntent.DismissError)
                        },
                        onRetry = {
                            viewModel.processIntent(MusicPlayerIntent.RetryLastAction)
                        }
                    )
                }
            }

            TrackList(
                tracks = state.availableTracks,
                currentTrack = state.currentTrack,
                onTrackSelected = { track ->
                    viewModel.processIntent(MusicPlayerIntent.SelectTrack(track))
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 20.dp)
            )

            PlayerControls(
                state = state,
                onPlayPause = {
                    if (state.isPlaying) {
                        viewModel.processIntent(MusicPlayerIntent.Pause)
                    } else {
                        viewModel.processIntent(MusicPlayerIntent.Play)
                    }
                },
                onStop = { viewModel.processIntent(MusicPlayerIntent.Stop) },
                onSeek = { progress, isUserInteracting ->
                    viewModel.processIntent(MusicPlayerIntent.Seek(progress, isUserInteracting))
                }
            )
        }
    }
}