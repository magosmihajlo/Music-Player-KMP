package com.musicplayer.data.player

import com.musicplayer.domain.models.PlaybackPosition
import com.musicplayer.domain.models.PlayerState
import kotlinx.coroutines.flow.StateFlow

expect class AudioPlayer() {

    val playerState: StateFlow<PlayerState>

    val playbackPosition: StateFlow<PlaybackPosition>

    suspend fun prepare(url: String, trackId: String)

    suspend fun play()

    suspend fun pause()

    suspend fun stop()

    suspend fun seekTo(positionMs: Long)

    fun release()
}

class AudioPlayerException(message: String, cause: Throwable? = null) : Exception(message, cause)
