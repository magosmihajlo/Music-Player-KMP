package com.musicplayer.data.repository

import com.musicplayer.domain.models.*
import com.musicplayer.domain.repository.ErrorMapperRepository

class ErrorMapperRepositoryImpl : ErrorMapperRepository {
    override fun mapToUIError(error: MusicPlayerError): UIError {
        return when (error) {
            is MusicPlayerError.NetworkError.NoConnection -> UIError(
                title = "No Internet Connection",
                message = "Please check your internet connection and try again.",
                icon = ErrorIcon.NETWORK,
                action = ErrorAction.CheckConnection,
                isRecoverable = true
            )

            is MusicPlayerError.NetworkError.Timeout -> UIError(
                title = "Connection Timeout",
                message = "The server is taking too long to respond. Please try again.",
                icon = ErrorIcon.NETWORK,
                action = ErrorAction.Retry,
                isRecoverable = true
            )

            is MusicPlayerError.NetworkError.ServerError -> UIError(
                title = "Server Error",
                message = "The music server is having issues (Error ${error.statusCode}). Please try again later.",
                icon = ErrorIcon.WARNING,
                action = ErrorAction.Retry,
                isRecoverable = true
            )

            is MusicPlayerError.NetworkError.LoadFailed -> UIError(
                title = "Failed to Load Track",
                message = "Unable to load this track. The file might be unavailable.",
                icon = ErrorIcon.WARNING,
                action = ErrorAction.SelectAnotherTrack,
                isRecoverable = true
            )

            is MusicPlayerError.TrackError.InvalidUrl -> UIError(
                title = "Invalid Track",
                message = "This track has an invalid URL and cannot be played.",
                icon = ErrorIcon.ERROR,
                action = ErrorAction.SelectAnotherTrack,
                isRecoverable = true
            )

            is MusicPlayerError.TrackError.UnsupportedFormat -> UIError(
                title = "Unsupported Format",
                message = "This audio format (${error.format}) is not supported.",
                icon = ErrorIcon.WARNING,
                action = ErrorAction.SelectAnotherTrack,
                isRecoverable = true
            )

            is MusicPlayerError.TrackError.CorruptedFile -> UIError(
                title = "Corrupted Audio File",
                message = "This audio file appears to be corrupted or incomplete.",
                icon = ErrorIcon.ERROR,
                action = ErrorAction.SelectAnotherTrack,
                isRecoverable = true
            )

            is MusicPlayerError.TrackError.InvalidMetadata -> UIError(
                title = "Invalid Track Information",
                message = "Unable to read track information: ${error.reason}",
                icon = ErrorIcon.WARNING,
                action = ErrorAction.SelectAnotherTrack,
                isRecoverable = true
            )

            is MusicPlayerError.PlayerError.NoTrackLoaded -> UIError(
                title = "No Track Selected",
                message = "Please select a track from the list first.",
                icon = ErrorIcon.INFO,
                action = ErrorAction.Dismiss,
                isRecoverable = true
            )

            is MusicPlayerError.PlayerError.InvalidState -> UIError(
                title = "Invalid Operation",
                message = "Cannot ${error.attemptedAction} right now. Current state: ${error.currentState}",
                icon = ErrorIcon.WARNING,
                action = ErrorAction.Dismiss,
                isRecoverable = true
            )

            is MusicPlayerError.PlayerError.NotInitialized -> UIError(
                title = "Player Not Ready",
                message = "The audio player is not ready. Please restart the app.",
                icon = ErrorIcon.ERROR,
                action = ErrorAction.Dismiss,
                isRecoverable = false
            )

            is MusicPlayerError.PlayerError.InternalError -> UIError(
                title = "Player Error",
                message = "An internal error occurred: ${error.details}",
                icon = ErrorIcon.ERROR,
                action = ErrorAction.Retry,
                isRecoverable = true
            )

            is MusicPlayerError.PlatformError.AndroidMediaPlayerError -> UIError(
                title = "Playback Error",
                message = "Media player encountered an error. Please try another track.",
                icon = ErrorIcon.ERROR,
                action = ErrorAction.SelectAnotherTrack,
                isRecoverable = true
            )

            is MusicPlayerError.PlatformError.IOSAVPlayerError -> UIError(
                title = "Playback Error",
                message = "Audio player encountered an error (${error.errorCode}). Please try another track.",
                icon = ErrorIcon.ERROR,
                action = ErrorAction.SelectAnotherTrack,
                isRecoverable = true
            )

            is MusicPlayerError.PlatformError.WebAudioError -> UIError(
                title = "Audio Error",
                message = error.errorMessage,
                icon = ErrorIcon.ERROR,
                action = ErrorAction.SelectAnotherTrack,
                isRecoverable = true
            )

            is MusicPlayerError.PermissionError.StoragePermissionDenied -> UIError(
                title = "Permission Required",
                message = "Storage access is required to play music. Please grant permission in settings.",
                icon = ErrorIcon.WARNING,
                action = ErrorAction.Dismiss,
                isRecoverable = false
            )

            is MusicPlayerError.PermissionError.AudioPermissionDenied -> UIError(
                title = "Permission Required",
                message = "Audio permission is required. Please grant permission in settings.",
                icon = ErrorIcon.WARNING,
                action = ErrorAction.Dismiss,
                isRecoverable = false
            )

            is MusicPlayerError.Unknown -> UIError(
                title = "Unexpected Error",
                message = error.originalMessage ?: "Something went wrong. Please try again.",
                icon = ErrorIcon.ERROR,
                action = ErrorAction.Retry,
                isRecoverable = true
            )
        }
    }
}