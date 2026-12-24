package com.nuvio.app.features.streamingplatform

import com.nuvio.app.features.tmdb.TmdbSettingsRepository

fun resolveStreamingPlatformWatchRegion(): String {
    val language = TmdbSettingsRepository.snapshot().language.lowercase()
    return when {
        language.startsWith("pt") -> "BR"
        language.startsWith("es") -> "ES"
        language.startsWith("fr") -> "FR"
        language.startsWith("de") -> "DE"
        language.startsWith("it") -> "IT"
        language.startsWith("ja") -> "JP"
        language.startsWith("ko") -> "KR"
        language.startsWith("hi") -> "IN"
        else -> STREAMING_PLATFORM_DEFAULT_WATCH_REGION
    }
}