package com.musicplayer.domain.repository

import com.musicplayer.domain.models.Track

interface TrackRepository {
    suspend fun getAvailableTracks(): Result<List<Track>>
}