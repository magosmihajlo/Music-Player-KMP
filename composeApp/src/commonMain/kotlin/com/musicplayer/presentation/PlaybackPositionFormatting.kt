package com.musicplayer.presentation

import com.musicplayer.domain.models.PlaybackPosition
import kotlin.math.floor

fun PlaybackPosition.formatCurrentPosition(): String = formatTime(currentPositionMs)

fun PlaybackPosition.formatDuration(): String =
    durationMs?.let { formatTime(it) } ?: "--:--"

private fun formatTime(milliseconds: Long): String {
    val totalSeconds = milliseconds / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}
