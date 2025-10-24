package com.musicplayer.domain.models

data class UIError(
    val title: String,
    val message: String,
    val icon: ErrorIcon,
    val action: ErrorAction,
    val isRecoverable: Boolean
)

enum class ErrorIcon {
    NETWORK,
    WARNING,
    ERROR,
    INFO
}

sealed class ErrorAction {
    data object Retry : ErrorAction()
    data object CheckConnection : ErrorAction()
    data object SelectAnotherTrack : ErrorAction()
    data object Dismiss : ErrorAction()
}