package com.musicplayer.musicplayer

import androidx.compose.ui.window.ComposeUIViewController
import com.musicplayer.di.dataModule
import com.musicplayer.di.domainModule
import com.musicplayer.di.presentationModule
import org.koin.core.context.startKoin

fun MainViewController() = ComposeUIViewController {
    initKoinIOS()
    App()
}

private fun initKoinIOS() {
    try {
        startKoin {
            modules(
                dataModule,
                domainModule,
                presentationModule
            )
        }
    } catch (e: Exception) {
        println("Koin already started: ${e.message}")
    }
}