package com.musicplayer.domain.repository

import com.musicplayer.domain.models.MusicPlayerError
import com.musicplayer.domain.models.UIError

interface ErrorMapperRepository {
    fun mapToUIError(error: MusicPlayerError): UIError
}