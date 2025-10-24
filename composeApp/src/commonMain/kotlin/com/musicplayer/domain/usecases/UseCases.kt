package com.musicplayer.domain.usecases

import com.musicplayer.domain.models.Track
import com.musicplayer.domain.repository.AudioPlayerRepository
import com.musicplayer.domain.repository.TrackRepository

class LoadTrackUseCase(
    private val repository: AudioPlayerRepository
) {
    suspend operator fun invoke(track: Track): Result<Unit> = runCatching {
        require(track.sourceUrl.isNotBlank()) { "Track source URL cannot be empty" }
        repository.loadTrack(track)
    }
}

class PlayTrackUseCase(
    private val repository: AudioPlayerRepository
) {
    suspend operator fun invoke(): Result<Unit> = runCatching {
        repository.play()
    }
}

class PauseTrackUseCase(
    private val repository: AudioPlayerRepository
) {
    suspend operator fun invoke(): Result<Unit> = runCatching {
        repository.pause()
    }
}

class StopTrackUseCase(
    private val repository: AudioPlayerRepository
) {
    suspend operator fun invoke(): Result<Unit> = runCatching {
        repository.stop()
    }
}

class SeekToPositionUseCase(
    private val repository: AudioPlayerRepository
) {
    suspend operator fun invoke(positionMs: Long): Result<Unit> = runCatching {
        require(positionMs >= 0) { "Position cannot be negative" }
        repository.seekTo(positionMs)
    }

    suspend fun invokeWithProgress(progress: Float): Result<Unit> = runCatching {
        require(progress in 0f..1f) { "Progress must be between 0.0 and 1.0" }
        repository.seekToProgress(progress)
    }
}

class GetAvailableTracksUseCase(
    private val trackRepository: TrackRepository
) {
    suspend operator fun invoke(): Result<List<Track>> {
        return trackRepository.getAvailableTracks()
    }
}
