package com.musicplayer.domain.models

data class Track (
    val id: String,
    val title: String,
    val artist: String,
    val sourceUrl: String,
    val durationMs: Long? = null,
    val artworkUrl: String? = null
)