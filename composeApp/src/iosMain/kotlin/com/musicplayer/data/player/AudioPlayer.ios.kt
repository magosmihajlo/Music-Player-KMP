package com.musicplayer.data.player

import com.musicplayer.domain.models.PlaybackPosition
import com.musicplayer.domain.models.PlayerState
import kotlinx.cinterop.ExperimentalForeignApi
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
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVFoundation.*
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMake
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSURL
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.darwin.NSObject

actual class AudioPlayer {
    private var avPlayer: AVPlayer? = null
    private var currentTrackId: String? = null
    private var timeObserver: Any? = null
    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.Main + job)

    private val _playerState = MutableStateFlow<PlayerState>(PlayerState.Idle)
    actual val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _playbackPosition = MutableStateFlow(PlaybackPosition())
    actual val playbackPosition: StateFlow<PlaybackPosition> = _playbackPosition.asStateFlow()

    private var completionObserver: NSObject? = null

    init {
        configureAudioSession()
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun configureAudioSession() {
        try {
            val audioSession = AVAudioSession.sharedInstance()
            audioSession.setCategory(
                category = AVAudioSessionCategoryPlayback,
                error = null
            )
            audioSession.setActive(true, null)
        } catch (e: Exception) {
            println("Failed to configure audio session: ${e.message}")
        }
    }

    actual suspend fun prepare(url: String, trackId: String) = withContext(Dispatchers.Main) {
        try {
            _playerState.value = PlayerState.Loading(trackId)
            currentTrackId = trackId

            cleanup()

            val nsUrl = NSURL.URLWithString(url)
                ?: throw AudioPlayerException("Invalid URL: $url")

            val playerItem = AVPlayerItem.playerItemWithURL(nsUrl)

            avPlayer = AVPlayer.playerWithPlayerItem(playerItem).apply {
                setupCompletionObserver(playerItem, trackId)
                setupTimeObserver()
            }

            observePlayerItemStatus(playerItem, trackId)

        } catch (e: Exception) {
            _playerState.value = PlayerState.Error(trackId, e.message ?: "Failed to prepare track")
            throw AudioPlayerException("Failed to prepare track", e)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun observePlayerItemStatus(playerItem: AVPlayerItem, trackId: String) {
        scope.launch {
            while (isActive) {
                when (playerItem.status) {
                    AVPlayerItemStatusReadyToPlay -> {
                        val duration = CMTimeGetSeconds(playerItem.duration)
                        val durationMs = if (duration.isFinite()) {
                            (duration * 1000).toLong()
                        } else {
                            null
                        }

                        _playbackPosition.value = PlaybackPosition(
                            currentPositionMs = 0L,
                            durationMs = durationMs
                        )
                        _playerState.value = PlayerState.Ready(trackId)
                        break
                    }
                    AVPlayerItemStatusFailed -> {
                        val error = playerItem.error?.localizedDescription ?: "Unknown error"
                        _playerState.value = PlayerState.Error(trackId, error)
                        break
                    }
                    else -> {
                        delay(100)
                    }
                }
            }
        }
    }

    private fun setupCompletionObserver(playerItem: AVPlayerItem, trackId: String) {
        completionObserver = NSNotificationCenter.defaultCenter.addObserverForName(
            name = AVPlayerItemDidPlayToEndTimeNotification,
            `object` = playerItem,
            queue = NSOperationQueue.mainQueue,
            usingBlock = {
                scope.launch {
                    _playerState.value = PlayerState.Stopped(trackId)
                }
            }
        ) as NSObject?
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun setupTimeObserver() {
        val player = avPlayer ?: return

        timeObserver?.let { player.removeTimeObserver(it) }

        val interval = CMTimeMakeWithSeconds(0.25, preferredTimescale = 600)

        timeObserver = player.addPeriodicTimeObserverForInterval(
            interval = interval,
            queue = null
        ) { time ->
            val seconds = CMTimeGetSeconds(time)
            if (seconds.isFinite()) {
                val positionMs = (seconds * 1000).toLong()
                _playbackPosition.value = _playbackPosition.value.copy(
                    currentPositionMs = positionMs
                )
            }
        }
    }

    actual suspend fun play() = withContext(Dispatchers.Main) {
        val player = avPlayer ?: throw AudioPlayerException("Player not initialized")
        val currentState = _playerState.value
        val trackId = currentState.getCurrentTrackId()
            ?: throw AudioPlayerException("No track loaded")

        if (!currentState.canPlay()) {
            throw AudioPlayerException("Cannot play in current state: $currentState")
        }

        try {
            player.play()
            _playerState.value = PlayerState.Playing(trackId)
        } catch (e: Exception) {
            _playerState.value = PlayerState.Error(trackId, e.message ?: "Failed to play")
            throw AudioPlayerException("Failed to start playback", e)
        }
    }

    actual suspend fun pause() = withContext(Dispatchers.Main) {
        val player = avPlayer ?: throw AudioPlayerException("Player not initialized")
        val currentState = _playerState.value
        val trackId = currentState.getCurrentTrackId()
            ?: throw AudioPlayerException("No track loaded")

        if (!currentState.canPause()) {
            throw AudioPlayerException("Cannot pause in current state: $currentState")
        }

        try {
            player.pause()
            _playerState.value = PlayerState.Paused(trackId)
        } catch (e: Exception) {
            _playerState.value = PlayerState.Error(trackId, e.message ?: "Failed to pause")
            throw AudioPlayerException("Failed to pause playback", e)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun stop() = withContext(Dispatchers.Main) {
        val player = avPlayer ?: throw AudioPlayerException("Player not initialized")
        val trackId = currentTrackId ?: throw AudioPlayerException("No track loaded")

        try {
            player.pause()
            val zeroTime = CMTimeMake(value = 0, timescale = 1)
            player.seekToTime(zeroTime)

            _playbackPosition.value = _playbackPosition.value.copy(currentPositionMs = 0L)
            _playerState.value = PlayerState.Stopped(trackId)
        } catch (e: Exception) {
            _playerState.value = PlayerState.Error(trackId, e.message ?: "Failed to stop")
            throw AudioPlayerException("Failed to stop playback", e)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun seekTo(positionMs: Long) = withContext(Dispatchers.Main) {
        val player = avPlayer ?: throw AudioPlayerException("Player not initialized")
        val currentState = _playerState.value

        if (!currentState.canSeek()) {
            throw AudioPlayerException("Cannot seek in current state: $currentState")
        }

        try {
            val seconds = positionMs / 1000.0
            val time = CMTimeMakeWithSeconds(seconds, preferredTimescale = 600)
            player.seekToTime(time)

            _playbackPosition.value = _playbackPosition.value.copy(currentPositionMs = positionMs)
        } catch (e: Exception) {
            throw AudioPlayerException("Failed to seek", e)
        }
    }

    actual fun release() {
        job.cancel()
        cleanup()
        _playerState.value = PlayerState.Idle
        _playbackPosition.value = PlaybackPosition()
    }

    private fun cleanup() {
        avPlayer?.let { player ->
            player.pause()
            timeObserver?.let { player.removeTimeObserver(it) }
            timeObserver = null
        }

        completionObserver?.let {
            NSNotificationCenter.defaultCenter.removeObserver(it)
        }
        completionObserver = null

        avPlayer = null
        currentTrackId = null
    }
}