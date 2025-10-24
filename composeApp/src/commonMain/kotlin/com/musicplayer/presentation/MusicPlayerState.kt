package com.musicplayer.presentation

import com.musicplayer.domain.models.PlaybackPosition
import com.musicplayer.domain.models.PlayerState
import com.musicplayer.domain.models.Track
import com.musicplayer.domain.models.UIError

data class MusicPlayerState(
    val availableTracks: List<Track> = emptyList(),
    val currentTrack: Track? = null,
    val playerState: PlayerState = PlayerState.Idle,
    val playbackPosition: PlaybackPosition = PlaybackPosition(),
    val isLoading: Boolean = false,
    val error: UIError? = null
) {
    val canPlay: Boolean
        get() = playerState.canPlay() && !isLoading

    val canPause: Boolean
        get() = playerState.canPause() && !isLoading

    val canStop: Boolean
        get() = playerState.canStop() && !isLoading

    val canSeek: Boolean
        get() = playerState.canSeek() && !isLoading

    val isPlaying: Boolean
        get() = playerState is PlayerState.Playing

    val isPaused: Boolean
        get() = playerState is PlayerState.Paused

    val formattedPosition: String
        get() = playbackPosition.formatCurrentPosition()

    val formattedDuration: String
        get() = playbackPosition.formatDuration()

    val progress: Float
        get() = playbackPosition.progress
}
