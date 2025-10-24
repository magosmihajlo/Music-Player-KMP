package com.musicplayer.domain.models

data class PlaybackPosition(
    val currentPositionMs: Long = 0L,
    val durationMs: Long? = null
) {
    val progress: Float
        get() = if (durationMs != null && durationMs > 0) {
            (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}