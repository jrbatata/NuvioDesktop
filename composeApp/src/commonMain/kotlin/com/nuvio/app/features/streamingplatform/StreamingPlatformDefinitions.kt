package com.nuvio.app.features.streamingplatform

import androidx.compose.ui.graphics.Color

/**
 * Curated streaming brands for the desktop sidebar rail.
 * [tmdbWatchProviderId] is resolved for [defaultWatchRegion] (BR); TMDB ids can differ per country.
 */
enum class StreamingPlatformId(val routeSlug: String) {
    DisneyPlus("disney-plus"),
    HboMax("hbo-max"),
    Netflix("netflix"),
    PrimeVideo("prime-video"),
    ParamountPlus("paramount-plus"),
    Telecine("telecine"),
    ;

    companion object {
        fun fromRouteSlug(slug: String): StreamingPlatformId? =
            entries.firstOrNull { it.routeSlug.equals(slug, ignoreCase = true) }
    }
}

data class StreamingPlatformDefinition(
    val id: StreamingPlatformId,
    val displayName: String,
    val shortLabel: String,
    val tmdbWatchProviderId: Int,
    val brandColor: Color,
    /** Lowercase tokens matched against addon/catalog titles on the home feed. */
    val addonKeywords: Set<String>,
)

internal const val STREAMING_PLATFORM_DEFAULT_WATCH_REGION = "BR"

val StreamingPlatformCatalog: List<StreamingPlatformDefinition> = listOf(
    StreamingPlatformDefinition(
        id = StreamingPlatformId.DisneyPlus,
        displayName = "Disney+",
        shortLabel = "D+",
        tmdbWatchProviderId = 337,
        brandColor = Color(0xFF113CCF),
        addonKeywords = setOf("disney", "disney+", "disney plus", "star+"),
    ),
    StreamingPlatformDefinition(
        id = StreamingPlatformId.HboMax,
        displayName = "HBO Max",
        shortLabel = "HBO",
        tmdbWatchProviderId = 384,
        brandColor = Color(0xFF5822B4),
        addonKeywords = setOf("hbo", "hbo max", "max"),
    ),
    StreamingPlatformDefinition(
        id = StreamingPlatformId.Netflix,
        displayName = "Netflix",
        shortLabel = "N",
        tmdbWatchProviderId = 8,
        brandColor = Color(0xFFE50914),
        addonKeywords = setOf("netflix"),
    ),
    StreamingPlatformDefinition(
        id = StreamingPlatformId.PrimeVideo,
        displayName = "Prime Video",
        shortLabel = "PV",
        tmdbWatchProviderId = 119,
        brandColor = Color(0xFF00A8E1),
        addonKeywords = setOf("prime", "amazon", "prime video"),
    ),
    StreamingPlatformDefinition(
        id = StreamingPlatformId.ParamountPlus,
        displayName = "Paramount+",
        shortLabel = "P+",
        tmdbWatchProviderId = 531,
        brandColor = Color(0xFF0064FF),
        addonKeywords = setOf("paramount", "paramount+"),
    ),
    StreamingPlatformDefinition(
        id = StreamingPlatformId.Telecine,
        displayName = "Telecine",
        shortLabel = "TC",
        tmdbWatchProviderId = 227,
        brandColor = Color(0xFF1A1A1A),
        addonKeywords = setOf("telecine"),
    ),
)

fun StreamingPlatformDefinition.matchesRouteSlug(slug: String): Boolean =
    id.routeSlug.equals(slug, ignoreCase = true)

fun streamingPlatformForSlug(slug: String): StreamingPlatformDefinition? =
    StreamingPlatformId.fromRouteSlug(slug)?.let { id ->
        StreamingPlatformCatalog.firstOrNull { it.id == id }
    }