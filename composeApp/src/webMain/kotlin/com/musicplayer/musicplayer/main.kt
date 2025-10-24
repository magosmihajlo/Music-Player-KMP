package com.musicplayer.musicplayer

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.musicplayer.di.dataModule
import com.musicplayer.di.domainModule
import com.musicplayer.di.presentationModule
import kotlinx.browser.document
import org.koin.core.context.startKoin

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoinWeb()

    ComposeViewport(document.body!!) {
        App()
    }
}

private fun initKoinWeb() {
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