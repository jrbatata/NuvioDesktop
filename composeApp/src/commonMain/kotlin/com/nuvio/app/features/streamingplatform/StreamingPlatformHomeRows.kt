package com.nuvio.app.features.streamingplatform

import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.stableKey
import com.nuvio.app.features.tmdb.TmdbEntityMediaType
import com.nuvio.app.features.tmdb.TmdbEntityRailType
import com.nuvio.app.features.tmdb.TmdbMetadataService
import com.nuvio.app.features.tmdb.TmdbSettingsRepository
import com.nuvio.app.features.watchprogress.ContinueWatchingItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

data class StreamingPlatformHomeRow(
    val platform: StreamingPlatformDefinition,
    val titleKey: String,
    val continueWatching: List<ContinueWatchingItem>,
    val highlights: List<MetaPreview>,
)

private const val HOME_PLATFORM_HIGHLIGHT_COUNT = 14
private const val WATCH_PROVIDER_LOOKUP_CONCURRENCY = 4

internal fun parseTmdbNumericId(metaId: String): Int? =
    metaId.trim()
        .removePrefix("tmdb:")
        .substringBefore(':')
        .toIntOrNull()

suspend fun buildStreamingPlatformHomeRows(
    continueWatchingItems: List<ContinueWatchingItem>,
    platforms: List<StreamingPlatformDefinition> = StreamingPlatformCatalog,
): List<StreamingPlatformHomeRow> {
    val settings = TmdbSettingsRepository.snapshot()
    if (!settings.enabled) return emptyList()
    val watchRegion = resolveStreamingPlatformWatchRegion()
    return withContext(Dispatchers.Default) {
        coroutineScope {
            platforms.map { platform ->
                async {
                    val cwForPlatform = filterContinueWatchingForPlatform(
                        items = continueWatchingItems,
                        platform = platform,
                        watchRegion = watchRegion,
                    )
                    val highlights = if (cwForPlatform.size < 6) {
                        fetchPlatformHighlights(platform, settings.language, watchRegion)
                    } else {
                        emptyList()
                    }
                    if (cwForPlatform.isEmpty() && highlights.isEmpty()) {
                        null
                    } else {
                        StreamingPlatformHomeRow(
                            platform = platform,
                            titleKey = platform.id.routeSlug,
                            continueWatching = cwForPlatform,
                            highlights = highlights,
                        )
                    }
                }
            }.awaitAll().filterNotNull()
        }
    }
}

private suspend fun filterContinueWatchingForPlatform(
    items: List<ContinueWatchingItem>,
    platform: StreamingPlatformDefinition,
    watchRegion: String,
): List<ContinueWatchingItem> {
    if (items.isEmpty()) return emptyList()
    val semaphore = Semaphore(WATCH_PROVIDER_LOOKUP_CONCURRENCY)
    return coroutineScope {
        items.map { item ->
            async {
                val tmdbId = parseTmdbNumericId(item.parentMetaId) ?: return@async null
                val providers = semaphore.withPermit {
                    TmdbMetadataService.flatrateWatchProviderIds(
                        mediaType = item.parentMetaType,
                        tmdbId = tmdbId,
                        watchRegion = watchRegion,
                    )
                }
                if (platform.watchProviderIds.any { it in providers }) item else null
            }
        }.awaitAll().filterNotNull()
    }
}

private suspend fun fetchPlatformHighlights(
    platform: StreamingPlatformDefinition,
    language: String,
    watchRegion: String,
): List<MetaPreview> {
    val tv = TmdbMetadataService.fetchWatchProviderRailPage(
        watchProviderIds = platform.watchProviderIds,
        watchRegion = watchRegion,
        mediaType = TmdbEntityMediaType.TV,
        railType = TmdbEntityRailType.POPULAR,
        language = language,
        page = 1,
    ).items
    if (tv.size >= HOME_PLATFORM_HIGHLIGHT_COUNT) return tv.take(HOME_PLATFORM_HIGHLIGHT_COUNT)
    val movies = TmdbMetadataService.fetchWatchProviderRailPage(
        watchProviderIds = platform.watchProviderIds,
        watchRegion = watchRegion,
        mediaType = TmdbEntityMediaType.MOVIE,
        railType = TmdbEntityRailType.POPULAR,
        language = language,
        page = 1,
    ).items
    return (tv + movies).distinctBy { it.stableKey() }.take(HOME_PLATFORM_HIGHLIGHT_COUNT)
}