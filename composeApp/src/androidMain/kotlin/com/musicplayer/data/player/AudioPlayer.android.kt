package com.musicplayer.data.player

import android.media.MediaPlayer
import com.musicplayer.domain.models.PlaybackPosition
import com.musicplayer.domain.models.PlayerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

actual class AudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var currentTrackId: String? = null
    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.Main + job)
    private var positionUpdateJob: Job? = null

    private val _playerState = MutableStateFlow<PlayerState>(PlayerState.Idle)
    actual val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _playbackPosition = MutableStateFlow(PlaybackPosition())
    actual val playbackPosition: StateFlow<PlaybackPosition> = _playbackPosition.asStateFlow()

    actual suspend fun prepare(url: String, trackId: String) = withContext(Dispatchers.IO) {
        try {
            _playerState.value = PlayerState.Loading(trackId)
            currentTrackId = trackId

            if (url.isBlank()) {
                throw IllegalArgumentException("Invalid URL: $url")            }

            mediaPlayer?.release()

            mediaPlayer = MediaPlayer().apply {
                setDataSource(url)

                setOnCompletionListener {
                    scope.launch {
                        _playerState.value = PlayerState.Stopped(trackId)
                        stopPositionUpdates()
                    }
                }

                setOnErrorListener { _, what, extra ->
                    scope.launch {
                        val errorMsg = "MediaPlayer error - what: $what, extra: $extra"
                        _playerState.value = PlayerState.Error(trackId, errorMsg)
                        stopPositionUpdates()
                    }
                    true
                }

                prepareAsync()

                setOnPreparedListener { mp ->
                    scope.launch {
                        val duration = mp.duration.toLong()
                        _playbackPosition.value = PlaybackPosition(
                            currentPositionMs = 0L,
                            durationMs = duration
                        )
                        _playerState.value = PlayerState.Ready(trackId)
                    }
                }
            }
        } catch (e: IllegalArgumentException) {
            throw AudioPlayerException("Invalid audio URL: $url", e)
        } catch (e: IOException) {
            throw AudioPlayerException("Network error loading track", e)
        } catch (e: Exception) {
            throw AudioPlayerException("Failed to prepare track: ${e::class.simpleName}", e)
        }
    }

    actual suspend fun play() = withContext(Dispatchers.IO) {
        val player = mediaPlayer ?: throw AudioPlayerException("Player not initialized")
        val currentState = _playerState.value
        val trackId = currentState.getCurrentTrackId()
            ?: throw AudioPlayerException("No track loaded")

        if (!currentState.canPlay()) {
            throw AudioPlayerException("Cannot play in current state: $currentState")
        }

        try {
            player.start()
            _playerState.value = PlayerState.Playing(trackId)
            startPositionUpdates()
        } catch (e: Exception) {
            _playerState.value = PlayerState.Error(trackId, e.message ?: "Failed to play")
            throw AudioPlayerException("Failed to start playback", e)
        }
    }

    actual suspend fun pause() = withContext(Dispatchers.IO) {
        val player = mediaPlayer ?: throw AudioPlayerException("Player not initialized")
        val currentState = _playerState.value
        val trackId = currentState.getCurrentTrackId()
            ?: throw AudioPlayerException("No track loaded")

        if (!currentState.canPause()) {
            throw AudioPlayerException("Cannot pause in current state: $currentState")
        }

        try {
            player.pause()
            _playerState.value = PlayerState.Paused(trackId)
            stopPositionUpdates()
        } catch (e: Exception) {
            _playerState.value = PlayerState.Error(trackId, e.message ?: "Failed to pause")
            throw AudioPlayerException("Failed to pause playback", e)
        }
    }

    actual suspend fun stop() = withContext(Dispatchers.IO) {
        val player = mediaPlayer ?: throw AudioPlayerException("Player not initialized")
        val trackId = currentTrackId ?: throw AudioPlayerException("No track loaded")

        try {
            if (player.isPlaying) {
                player.pause()
            }
            player.seekTo(0)

            _playbackPosition.value = _playbackPosition.value.copy(currentPositionMs = 0L)
            _playerState.value = PlayerState.Stopped(trackId)
            stopPositionUpdates()
        } catch (e: Exception) {
            _playerState.value = PlayerState.Error(trackId, e.message ?: "Failed to stop")
            throw AudioPlayerException("Failed to stop playback", e)
        }
    }

    actual suspend fun seekTo(positionMs: Long) = withContext(Dispatchers.IO) {
        val player = mediaPlayer ?: throw AudioPlayerException("Player not initialized")
        val currentState = _playerState.value

        if (!currentState.canSeek()) {
            throw AudioPlayerException("Cannot seek in current state: $currentState")
        }

        try {
            player.seekTo(positionMs.toInt())
            _playbackPosition.value = _playbackPosition.value.copy(currentPositionMs = positionMs)
        } catch (e: Exception) {
            throw AudioPlayerException("Failed to seek", e)
        }
    }

    actual fun release() {
        stopPositionUpdates()
        job.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
        currentTrackId = null
        _playerState.value = PlayerState.Idle
        _playbackPosition.value = PlaybackPosition()
    }

    private fun startPositionUpdates() {
        stopPositionUpdates()
        positionUpdateJob = scope.launch {
            while (isActive && _playerState.value is PlayerState.Playing) {
                mediaPlayer?.let { player ->
                    val currentPosition = player.currentPosition.toLong()
                    _playbackPosition.value = _playbackPosition.value.copy(
                        currentPositionMs = currentPosition
                    )
                }
                delay(250)
            }
        }
    }

    private fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }
}
