package com.musicplayer.domain.models

sealed class PlayerState {
    data object Idle : PlayerState()
    data class Loading(val trackId: String) : PlayerState()
    data class Ready(val trackId: String) : PlayerState()
    data class Playing(val trackId: String) : PlayerState()
    data class Paused(val trackId: String) : PlayerState()
    data class Stopped(val trackId: String) : PlayerState()
    data class Error(val trackId: String?, val message: String) : PlayerState()

    fun canPlay(): Boolean = when (this) {
        is Ready, is Paused, is Stopped -> true
        else -> false
    }

    fun canPause(): Boolean = this is Playing

    fun canStop(): Boolean = when (this) {
        is Playing, is Paused -> true
        else -> false
    }

    fun canSeek(): Boolean = when (this) {
        is Ready, is Playing, is Paused, is Stopped -> true
        else -> false
    }

    fun getCurrentTrackId(): String? = when (this) {
        is Loading -> trackId
        is Ready -> trackId
        is Playing -> trackId
        is Paused -> trackId
        is Stopped -> trackId
        is Error -> trackId
        is Idle -> null
    }
}