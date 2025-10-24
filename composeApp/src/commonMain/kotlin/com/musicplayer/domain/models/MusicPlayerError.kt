package com.musicplayer.domain.models

sealed class MusicPlayerError(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause) {

    sealed class NetworkError(message: String, cause: Throwable? = null) :
        MusicPlayerError(message, cause) {

        class NoConnection : NetworkError("No internet connection available")
        class Timeout : NetworkError("Connection timed out")
        data class ServerError(val statusCode: Int) : NetworkError("Server error: HTTP $statusCode")
        data class LoadFailed(val url: String, override val cause: Throwable?) : NetworkError("Failed to load audio from: $url", cause)
    }

    sealed class TrackError(message: String, cause: Throwable? = null) :
        MusicPlayerError(message, cause) {

        data class InvalidUrl(val url: String) : TrackError("Invalid track URL: $url")
        data class UnsupportedFormat(val format: String) : TrackError("Unsupported audio format: $format")
        data class CorruptedFile(val trackId: String) : TrackError("Audio file is corrupted: $trackId")
        data class InvalidMetadata(val reason: String) : TrackError("Invalid track metadata: $reason")
    }

    sealed class PlayerError(message: String, cause: Throwable? = null) :
        MusicPlayerError(message, cause) {

        class NoTrackLoaded : PlayerError("No track loaded")
        data class InvalidState(val currentState: PlayerState, val attemptedAction: String) : PlayerError("Cannot $attemptedAction in state: $currentState")
        class NotInitialized : PlayerError("Audio player not initialized")
        data class InternalError(val details: String, override val cause: Throwable? = null) : PlayerError("Player error: $details", cause)
    }

    sealed class PlatformError(message: String, cause: Throwable? = null) :
        MusicPlayerError(message, cause) {

        data class AndroidMediaPlayerError(val what: Int, val extra: Int) : PlatformError("MediaPlayer error: what=$what, extra=$extra")
        data class IOSAVPlayerError(val errorCode: String) : PlatformError("AVPlayer error: $errorCode")
        data class WebAudioError(val errorCode: Int, val errorMessage: String) : PlatformError("Web Audio error: $errorMessage (code: $errorCode)")
    }

    sealed class PermissionError(message: String) : MusicPlayerError(message) {

        class StoragePermissionDenied : PermissionError("Storage permission denied")
        class AudioPermissionDenied : PermissionError("Audio permission denied")
    }

    data class Unknown(val originalMessage: String?, override val cause: Throwable? = null) :
        MusicPlayerError(originalMessage ?: "An unknown error occurred", cause)
}

fun Throwable.toMusicPlayerError(): MusicPlayerError {
    return when (this) {
        is MusicPlayerError -> this
        else -> when {
            message?.contains("network", ignoreCase = true) == true ||
                    message?.contains("connection", ignoreCase = true) == true ->
                MusicPlayerError.NetworkError.NoConnection()
            message?.contains("timeout", ignoreCase = true) == true ->
                MusicPlayerError.NetworkError.Timeout()
            else -> MusicPlayerError.Unknown(message, this)
        }
    }
}