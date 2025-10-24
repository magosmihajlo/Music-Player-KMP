package com.musicplayer.data.source

import com.musicplayer.domain.models.Track
import com.musicplayer.domain.repository.TrackRepository

class SampleTrackRepositoryImpl : TrackRepository {
    override suspend fun getAvailableTracks(): Result<List<Track>> = runCatching {
        listOf(
            Track(
                id = "1",
                title = "Ambient Dreams",
                artist = "Sample Artist",
                sourceUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                durationMs = 348000L,
                artworkUrl = null
            ),
            Track(
                id = "2",
                title = "Electronic Waves",
                artist = "Demo Creator",
                sourceUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                durationMs = 321000L,
                artworkUrl = null
            ),
            Track(
                id = "3",
                title = "Jazz Fusion",
                artist = "Test Band",
                sourceUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
                durationMs = 355000L,
                artworkUrl = null
            )
        )
    }
}