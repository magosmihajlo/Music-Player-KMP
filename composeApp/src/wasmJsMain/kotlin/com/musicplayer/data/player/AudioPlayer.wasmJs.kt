package com.musicplayer.data.player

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
import org.w3c.dom.Audio

actual class AudioPlayer {
    private var audioElement: Audio? = null
    private var currentTrackId: String? = null
    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.Main + job)
    private var positionUpdateJob: Job? = null
    private var isSeeking = false


    private val _playerState = MutableStateFlow<PlayerState>(PlayerState.Idle)
    actual val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _playbackPosition = MutableStateFlow(PlaybackPosition())
    actual val playbackPosition: StateFlow<PlaybackPosition> = _playbackPosition.asStateFlow()

    actual suspend fun prepare(url: String, trackId: String) {
        try {
            _playerState.value = PlayerState.Loading(trackId)
            currentTrackId = trackId

            cleanup()

            audioElement = Audio(url).apply {
                preload = "auto"
                setupEventListeners(this, trackId)
                load()
            }

        } catch (e: Exception) {
            _playerState.value = PlayerState.Error(trackId, e.message ?: "Failed to prepare track")
            throw AudioPlayerException("Failed to prepare track", e)
        }
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    private fun setupEventListeners(audio: Audio, trackId: String) {
        audio.oncanplaythrough = {
            scope.launch {
                if (_playerState.value is PlayerState.Loading) {
                    val durationSeconds = audio.duration
                    val durationMs = if (durationSeconds.isFinite()) {
                        (durationSeconds * 1000).toLong()
                    } else {
                        null
                    }

                    _playbackPosition.value = PlaybackPosition(
                        currentPositionMs = 0L,
                        durationMs = durationMs
                    )
                    _playerState.value = PlayerState.Ready(trackId)
                }
            }
        }

        audio.onplay = {
            scope.launch {
                _playerState.value = PlayerState.Playing(trackId)
                startPositionUpdates()
            }
        }

        audio.onpause = {
            scope.launch {
                if (!audio.ended) {
                    _playerState.value = PlayerState.Paused(trackId)
                    stopPositionUpdates()
                }
            }
        }

        audio.onended = {
            scope.launch {
                _playerState.value = PlayerState.Stopped(trackId)
                stopPositionUpdates()
                _playbackPosition.value = _playbackPosition.value.copy(currentPositionMs = 0L)
            }
        }

        audio.onerror = { _: JsAny?, _: String, _: Int, _: Int, _: JsAny? ->
            scope.launch {
                val errorMsg = when (audio.error?.code) {
                    1.toShort() -> "MEDIA_ERR_ABORTED: Playback aborted"
                    2.toShort() -> "MEDIA_ERR_NETWORK: Network error"
                    3.toShort() -> "MEDIA_ERR_DECODE: Decoding error"
                    4.toShort() -> "MEDIA_ERR_SRC_NOT_SUPPORTED: Source not supported"
                    else -> "Unknown error"
                }
                _playerState.value = PlayerState.Error(trackId, errorMsg)
                stopPositionUpdates()
            }
            null
        }


        audio.onwaiting = {
            scope.launch {
                println("Audio buffering...")
            }
        }

        audio.ondurationchange = {
            scope.launch {
                val durationSeconds = audio.duration
                if (durationSeconds.isFinite()) {
                    val durationMs = (durationSeconds * 1000).toLong()
                    _playbackPosition.value = _playbackPosition.value.copy(durationMs = durationMs)
                }
            }
        }

        audio.onseeked = {
            scope.launch {
                val currentSeconds = audio.currentTime
                if (currentSeconds.isFinite()) {
                    val currentPositionMs = (currentSeconds * 1000).toLong()
                    _playbackPosition.value = _playbackPosition.value.copy(
                        currentPositionMs = currentPositionMs
                    )
                }
                isSeeking = false
            }
        }

        audio.onseeking = {
            scope.launch {
                isSeeking = true
            }
        }
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    actual suspend fun play() {
        val audio = audioElement ?: throw AudioPlayerException("Player not initialized")
        val currentState = _playerState.value
        val trackId = currentState.getCurrentTrackId()
            ?: throw AudioPlayerException("No track loaded")

        if (!currentState.canPlay()) {
            throw AudioPlayerException("Cannot play in current state: $currentState")
        }

        try {
            audio.play()
        } catch (e: Exception) {
            _playerState.value = PlayerState.Error(trackId, e.message ?: "Failed to play")
            throw AudioPlayerException("Failed to start playback", e)
        }
    }

    actual suspend fun pause() {
        val audio = audioElement ?: throw AudioPlayerException("Player not initialized")
        val currentState = _playerState.value
        val trackId = currentState.getCurrentTrackId()
            ?: throw AudioPlayerException("No track loaded")

        if (!currentState.canPause()) {
            throw AudioPlayerException("Cannot pause in current state: $currentState")
        }

        try {
            audio.pause()
        } catch (e: Exception) {
            _playerState.value = PlayerState.Error(trackId, e.message ?: "Failed to pause")
            throw AudioPlayerException("Failed to pause playback", e)
        }
    }

    actual suspend fun stop() {
        val audio = audioElement ?: throw AudioPlayerException("Player not initialized")
        val trackId = currentTrackId ?: throw AudioPlayerException("No track loaded")

        try {

            stopPositionUpdates()

            audio.pause()
            audio.currentTime = 0.0

            _playbackPosition.value = _playbackPosition.value.copy(currentPositionMs = 0L)

            _playerState.value = PlayerState.Stopped(trackId)

            println("AudioPlayer: Stopped track $trackId")
        } catch (e: Exception) {
            _playerState.value = PlayerState.Error(trackId, e.message ?: "Failed to stop")
            throw AudioPlayerException("Failed to stop playback", e)
        }
    }

    actual suspend fun seekTo(positionMs: Long) {
        val audio = audioElement ?: throw AudioPlayerException("Player not initialized")
        val currentState = _playerState.value

        if (!currentState.canSeek()) {
            throw AudioPlayerException("Cannot seek in current state: $currentState")
        }

        try {
            isSeeking = true
            val seconds = positionMs / 1000.0

            audio.currentTime = seconds

            println("AudioPlayer: Seeking to ${positionMs}ms (${seconds}s)")
        } catch (e: Exception) {
            isSeeking = false
            throw AudioPlayerException("Failed to seek", e)
        }
    }

    actual fun release() {
        job.cancel()
        cleanup()
        _playerState.value = PlayerState.Idle
        _playbackPosition.value = PlaybackPosition()
        currentTrackId = null
    }

    private fun startPositionUpdates() {
        stopPositionUpdates()
        positionUpdateJob = scope.launch {
            while (isActive && _playerState.value is PlayerState.Playing) {
                if (!isSeeking) {
                    audioElement?.let { audio ->
                        val currentSeconds = audio.currentTime
                        if (currentSeconds.isFinite()) {
                            val currentPositionMs = (currentSeconds * 1000).toLong()
                            _playbackPosition.value = _playbackPosition.value.copy(
                                currentPositionMs = currentPositionMs
                            )
                        }
                    }
                }
                delay(250)
            }
        }
    }

    private fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    private fun cleanup() {
        stopPositionUpdates()
        isSeeking = false
        audioElement?.let { audio ->
            audio.pause()
            audio.src = ""
            audio.oncanplaythrough = null
            audio.onplay = null
            audio.onpause = null
            audio.onended = null
            audio.onerror = null
            audio.onwaiting = null
            audio.ondurationchange = null
            audio.ontimeupdate = null
            audio.onseeked = null
        }
        audioElement = null
    }
}