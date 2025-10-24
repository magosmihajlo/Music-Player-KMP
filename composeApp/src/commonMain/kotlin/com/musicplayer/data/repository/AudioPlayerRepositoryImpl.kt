package com.musicplayer.data.repository

import com.musicplayer.data.player.AudioPlayer
import com.musicplayer.domain.models.PlaybackPosition
import com.musicplayer.domain.models.PlayerState
import com.musicplayer.domain.models.Track
import com.musicplayer.domain.repository.AudioPlayerRepository
import kotlinx.coroutines.flow.StateFlow

class AudioPlayerRepositoryImpl(
    private val audioPlayer: AudioPlayer
) : AudioPlayerRepository {

    private var currentTrack: Track? = null

    override val playerState: StateFlow<PlayerState> = audioPlayer.playerState
    override val playbackPosition: StateFlow<PlaybackPosition> = audioPlayer.playbackPosition

    override fun getCurrentTrack(): Track? = currentTrack



    override suspend fun loadTrack(track: Track) {
        currentTrack = track
        audioPlayer.prepare(track.sourceUrl, track.id)
    }

    override suspend fun play() {
        requireTrackLoaded()
        audioPlayer.play()
    }

    override suspend fun pause() {
        requireTrackLoaded()
        audioPlayer.pause()
    }

    override suspend fun stop() {
        requireTrackLoaded()
        audioPlayer.stop()
    }

    override suspend fun seekTo(positionMs: Long) {
        requireTrackLoaded()
        audioPlayer.seekTo(positionMs)
    }

    override suspend fun seekToProgress(progress: Float) {
        requireTrackLoaded()

        val duration = playbackPosition.value.durationMs
            ?: throw IllegalStateException("Cannot seek: duration is unknown")
        val safeProgress = progress.coerceIn(0f, 1f)
        val newPositionMs = (duration * safeProgress).toLong()
        audioPlayer.seekTo(newPositionMs)
    }

    override fun release() {
        audioPlayer.release()
        currentTrack = null
    }

    private fun requireTrackLoaded() {
        require(currentTrack != null) { "No track loaded" }
    }
}
