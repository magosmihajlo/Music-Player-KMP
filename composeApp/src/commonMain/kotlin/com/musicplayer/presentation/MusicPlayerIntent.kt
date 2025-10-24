package com.musicplayer.presentation

import com.musicplayer.domain.models.Track

sealed class MusicPlayerIntent {

    data class SelectTrack(val track: Track) : MusicPlayerIntent()
    data object Play : MusicPlayerIntent()
    data object Pause : MusicPlayerIntent()
    data object Stop : MusicPlayerIntent()
    data class Seek(val progress: Float, val isUserInteracting: Boolean = false) : MusicPlayerIntent()
    data object DismissError : MusicPlayerIntent()
    data object LoadTracks : MusicPlayerIntent()
    data object RetryLastAction : MusicPlayerIntent()

}
