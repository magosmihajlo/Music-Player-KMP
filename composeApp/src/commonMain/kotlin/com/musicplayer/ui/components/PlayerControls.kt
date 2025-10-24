package com.musicplayer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.musicplayer.domain.models.PlayerState
import com.musicplayer.domain.models.Track
import com.musicplayer.presentation.MusicPlayerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush


@Composable
fun PlayerControls(
    state: MusicPlayerState,
    onPlayPause: () -> Unit,
    onStop: () -> Unit,
    onSeek: (Float, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.shadow(
            elevation = 16.dp,
            shape = RoundedCornerShape(20.dp),
            ambientColor = Color(0xFF1DB954).copy(alpha = 0.2f),
            spotColor = Color(0xFF1DB954).copy(alpha = 0.2f)
        ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1A1A)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1E1E1E),
                            Color(0xFF1A1A1A)
                        )
                    )
                )
                .padding(28.dp)
        ) {
            NowPlayingInfo(state.currentTrack)

            Spacer(modifier = Modifier.height(32.dp))

            SeekBar(
                progress = state.progress,
                enabled = state.canSeek,
                onSeek = onSeek
            )

            Spacer(modifier = Modifier.height(12.dp))

            TimeLabels(
                currentPosition = state.formattedPosition,
                duration = state.formattedDuration
            )

            Spacer(modifier = Modifier.height(32.dp))

            ControlButtons(
                isPlaying = state.isPlaying,
                canPlay = state.canPlay,
                canPause = state.canPause,
                canStop = state.canStop,
                onPlayPause = onPlayPause,
                onStop = onStop
            )

            Spacer(modifier = Modifier.height(20.dp))
            StateIndicator(state.playerState)
        }
    }
}

@Composable
private fun NowPlayingInfo(track: Track?) {
    if (track != null) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = track.title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = track.artist,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFB3B3B3),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        Text(
            text = "No track selected",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF808080),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SeekBar(
    progress: Float,
    enabled: Boolean,
    onSeek: (Float, Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Slider(
            value = progress,
            onValueChange = { newProgress ->
                onSeek(newProgress, true)
            },
            onValueChangeFinished = {
                onSeek(progress, false)
            },
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF1DB954),
                activeTrackColor = Color(0xFF1DB954),
                inactiveTrackColor = Color(0xFF404040),
                disabledThumbColor = Color(0xFF606060),
                disabledActiveTrackColor = Color(0xFF303030)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TimeLabels(
    currentPosition: String,
    duration: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = currentPosition,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFB3B3B3)
        )
        Text(
            text = duration,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFB3B3B3)
        )
    }
}

@Composable
private fun ControlButtons(
    isPlaying: Boolean,
    canPlay: Boolean,
    canPause: Boolean,
    canStop: Boolean,
    onPlayPause: () -> Unit,
    onStop: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .shadow(
                    elevation = if (canStop) 12.dp else 0.dp,
                    shape = CircleShape,
                    ambientColor = if (canStop) Color(0xFFFF6B35) else Color.Transparent,
                    spotColor = if (canStop) Color(0xFFFF6B35) else Color.Transparent
                )
                .clip(CircleShape)
                .background(
                    if (canStop) {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFF6B35),
                                Color(0xFFFF8C42)
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF2A2A2A),
                                Color(0xFF2A2A2A)
                            )
                        )
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onStop,
                enabled = canStop,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = Icons.Filled.Stop,
                    contentDescription = "Stop",
                    tint = if (canStop) Color.White else Color(0xFF505050),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(32.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .shadow(
                    elevation = if (canPlay || canPause) 16.dp else 0.dp,
                    shape = CircleShape,
                    ambientColor = if (canPlay || canPause) Color(0xFF1DB954) else Color.Transparent,
                    spotColor = if (canPlay || canPause) Color(0xFF1DB954) else Color.Transparent
                )
                .clip(CircleShape)
                .background(
                    if (canPlay || canPause) {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF1ED760),
                                Color(0xFF1DB954)
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF2A2A2A),
                                Color(0xFF2A2A2A)
                            )
                        )
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onPlayPause,
                enabled = canPlay || canPause,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = if (canPlay || canPause) Color.White else Color(0xFF505050),
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

@Composable
private fun StateIndicator(playerState: PlayerState) {
    val stateText = when (playerState) {
        is PlayerState.Idle -> "Ready to play"
        is PlayerState.Loading -> "Loading track..."
        is PlayerState.Ready -> "Ready"
        is PlayerState.Playing -> "Now Playing"
        is PlayerState.Paused -> "Paused"
        is PlayerState.Stopped -> "Stopped"
        is PlayerState.Error -> "Error: ${playerState.message}"
    }

    val stateColor = when (playerState) {
        is PlayerState.Playing -> Color(0xFF1DB954)
        is PlayerState.Loading -> Color(0xFF1DB954).copy(alpha = 0.7f)
        is PlayerState.Error -> Color(0xFFFF6B6B)
        is PlayerState.Paused -> Color(0xFFFFB74D)
        else -> Color(0xFF808080)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(stateColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stateText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = stateColor,
            textAlign = TextAlign.Center
        )
    }
}