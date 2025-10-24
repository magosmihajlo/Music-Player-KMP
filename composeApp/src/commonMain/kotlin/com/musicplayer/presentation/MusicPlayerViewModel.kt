package com.musicplayer.presentation

import com.musicplayer.domain.models.MusicPlayerError
import com.musicplayer.domain.models.Track
import com.musicplayer.domain.models.toMusicPlayerError
import com.musicplayer.domain.repository.AudioPlayerRepository
import com.musicplayer.domain.repository.ErrorMapperRepository
import com.musicplayer.domain.usecases.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class MusicPlayerViewModel(
    private val repository: AudioPlayerRepository,
    private val loadTrackUseCase: LoadTrackUseCase,
    private val playTrackUseCase: PlayTrackUseCase,
    private val pauseTrackUseCase: PauseTrackUseCase,
    private val stopTrackUseCase: StopTrackUseCase,
    private val seekToPositionUseCase: SeekToPositionUseCase,
    private val getAvailableTracksUseCase: GetAvailableTracksUseCase,
    private val errorMapperRepository: ErrorMapperRepository
) {
    private val viewModelScope = CoroutineScope(Dispatchers.Main + Job())

    private val _state = MutableStateFlow(MusicPlayerState())
    val state: StateFlow<MusicPlayerState> = _state.asStateFlow()

    private var isUserSeeking = false

    private var lastFailedIntent: MusicPlayerIntent? = null

    init {
        println("ViewModel init START")

        repository.playerState
            .onEach { playerState ->
                println("ViewModel received playerState: $playerState")
                _state.value = _state.value.copy(
                    playerState = playerState,
                    isLoading = false
                )

                if (_state.value.error != null) {
                    _state.value = _state.value.copy(error = null)
                }
            }
            .launchIn(viewModelScope)

        repository.playbackPosition
            .onEach { position ->
                if (!isUserSeeking) {
                    _state.value = _state.value.copy(playbackPosition = position)
                }
            }
            .launchIn(viewModelScope)

        println("ViewModel about to load tracks")
        processIntent(MusicPlayerIntent.LoadTracks)
        println("ViewModel init END")
    }

    fun processIntent(intent: MusicPlayerIntent) {
        viewModelScope.launch {
            when (intent) {
                is MusicPlayerIntent.LoadTracks -> handleLoadTracks()
                is MusicPlayerIntent.SelectTrack -> handleSelectTrack(intent.track)
                is MusicPlayerIntent.Play -> handlePlay()
                is MusicPlayerIntent.Pause -> handlePause()
                is MusicPlayerIntent.Stop -> handleStop()
                is MusicPlayerIntent.Seek -> handleSeek(intent.progress, intent.isUserInteracting)
                is MusicPlayerIntent.DismissError -> handleDismissError()
                is MusicPlayerIntent.RetryLastAction -> handleRetry()
            }
        }
    }

    private suspend fun <T> executeUseCase(
        intent: MusicPlayerIntent? = null,
        useCase: suspend () -> Result<T>,
        onSuccess: (T) -> Unit = {}
    ): Result<T> {
        _state.value = _state.value.copy(isLoading = true)

        return useCase()
            .onSuccess { result ->
                onSuccess(result)
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = null
                )
                lastFailedIntent = null
            }
            .onFailure { throwable ->
                val musicPlayerError = throwable.toMusicPlayerError()

                val uiError = errorMapperRepository.mapToUIError(musicPlayerError)

                logError(musicPlayerError)

                if (intent != null && uiError.isRecoverable) {
                    lastFailedIntent = intent
                }

                _state.value = _state.value.copy(
                    error = uiError,
                    isLoading = false
                )
            }
    }

    private fun logError(error: MusicPlayerError) {
        val category = when (error) {
            is MusicPlayerError.NetworkError -> "network"
            is MusicPlayerError.TrackError -> "track"
            is MusicPlayerError.PlayerError -> "player"
            is MusicPlayerError.PlatformError -> "platform"
            is MusicPlayerError.PermissionError -> "permission"
            is MusicPlayerError.Unknown -> "unknown"
        }
        println("MusicPlayer Error [$category]: ${error.message}")
        error.cause?.let {
            println("Caused by: ${it.message}")
            it.printStackTrace()
        }
    }

    private suspend fun handleLoadTracks() {
        println("Calling getAvailableTracksUseCase")

        getAvailableTracksUseCase()
            .onSuccess { tracks ->
                println("Got ${tracks.size} tracks")
                _state.value = _state.value.copy(
                    availableTracks = tracks,
                    isLoading = false
                )
                println("handleLoadTracks SUCCESS")
            }
            .onFailure { throwable ->
                val error = throwable.toMusicPlayerError()
                println("handleLoadTracks ERROR: ${error.message}")

                val uiError = errorMapperRepository.mapToUIError(error)
                logError(error)

                _state.value = _state.value.copy(
                    error = uiError,
                    isLoading = false
                )
            }
    }

    private suspend fun handleSelectTrack(track: Track) {
        val intent = MusicPlayerIntent.SelectTrack(track)
        executeUseCase(
            intent = intent,
            useCase = { loadTrackUseCase(track) },
            onSuccess = {
                _state.value = _state.value.copy(currentTrack = track)
            }
        )
    }

    private suspend fun handlePlay() {
        executeUseCase(
            intent = MusicPlayerIntent.Play,
            useCase = playTrackUseCase::invoke
        )
    }

    private suspend fun handlePause() {
        executeUseCase(
            intent = MusicPlayerIntent.Pause,
            useCase = pauseTrackUseCase::invoke
        )
    }

    private suspend fun handleStop() {
        executeUseCase(
            intent = MusicPlayerIntent.Stop,
            useCase = stopTrackUseCase::invoke
        )
    }

    private suspend fun handleSeek(progress: Float, isUserInteracting: Boolean) {
        if (isUserInteracting) {
            isUserSeeking = true
            val currentPosition = _state.value.playbackPosition
            val duration = currentPosition.durationMs
            if (duration != null) {
                val newPositionMs = (duration * progress.coerceIn(0f, 1f)).toLong()
                _state.value = _state.value.copy(
                    playbackPosition = currentPosition.copy(currentPositionMs = newPositionMs)
                )
            }
        } else {
            executeUseCase(
                intent = MusicPlayerIntent.Seek(progress, false),
                useCase = { seekToPositionUseCase.invokeWithProgress(progress) },
                onSuccess = {
                    isUserSeeking = false
                    println("Seek successful")
                }
            ).also {
                if (it.isFailure) {
                    isUserSeeking = false
                }
            }
        }
    }

    private fun handleDismissError() {
        _state.value = _state.value.copy(error = null)
        lastFailedIntent = null
    }

    private fun handleRetry() {
        lastFailedIntent?.let { intent ->
            println("Retrying last failed action: $intent")
            processIntent(intent)
        }
    }

    fun onCleared() {
        viewModelScope.cancel()
        repository.release()
    }
}