package com.musicplayer.domain.repository

import com.musicplayer.domain.models.PlaybackPosition
import com.musicplayer.domain.models.PlayerState
import com.musicplayer.domain.models.Track
import kotlinx.coroutines.flow.StateFlow

interface AudioPlayerRepository {
    val playerState: StateFlow<PlayerState>
    val playbackPosition: StateFlow<PlaybackPosition>

    fun getCurrentTrack(): Track?

    suspend fun loadTrack(track: Track)
    suspend fun play()
    suspend fun pause()
    suspend fun stop()
    suspend fun seekTo(positionMs: Long)
    suspend fun seekToProgress(progress: Float)

    fun release()
}
