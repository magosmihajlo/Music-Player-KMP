package com.musicplayer.di

import com.musicplayer.data.player.AudioPlayer
import com.musicplayer.data.repository.AudioPlayerRepositoryImpl
import com.musicplayer.data.repository.ErrorMapperRepositoryImpl
import com.musicplayer.data.source.SampleTrackRepositoryImpl
import com.musicplayer.domain.repository.AudioPlayerRepository
import com.musicplayer.domain.repository.ErrorMapperRepository
import com.musicplayer.domain.repository.TrackRepository
import com.musicplayer.domain.usecases.*
import com.musicplayer.presentation.MusicPlayerViewModel
import org.koin.dsl.module

val dataModule = module {

    single { AudioPlayer() }
    single<AudioPlayerRepository> { AudioPlayerRepositoryImpl(get()) }
    single<ErrorMapperRepository> { ErrorMapperRepositoryImpl() }
    single<TrackRepository> { SampleTrackRepositoryImpl() }

}

val domainModule = module {
    factory { LoadTrackUseCase(get()) }
    factory { PlayTrackUseCase(get()) }
    factory { PauseTrackUseCase(get()) }
    factory { StopTrackUseCase(get()) }
    factory { SeekToPositionUseCase(get()) }
    factory { GetAvailableTracksUseCase(get()) }
}

val presentationModule = module {
    factory {
        MusicPlayerViewModel(
            repository = get(),
            loadTrackUseCase = get(),
            playTrackUseCase = get(),
            pauseTrackUseCase = get(),
            stopTrackUseCase = get(),
            seekToPositionUseCase = get(),
            getAvailableTracksUseCase = get(),
            errorMapperRepository = get()
        )
    }
}

