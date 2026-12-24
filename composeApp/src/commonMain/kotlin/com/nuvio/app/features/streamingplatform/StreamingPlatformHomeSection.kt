package com.nuvio.app.features.streamingplatform

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.components.HomeCatalogRowSection
import com.nuvio.app.features.home.stableKey
import com.nuvio.app.features.watchprogress.ContinueWatchingItem
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.streaming_platform_home_row_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun StreamingPlatformHomeRowSection(
    row: StreamingPlatformHomeRow,
    sectionPadding: Dp,
    watchedKeys: Set<String>,
    fullyWatchedSeriesKeys: Set<String>,
    onPosterClick: ((MetaPreview) -> Unit)?,
    onPosterLongClick: ((MetaPreview) -> Unit)?,
    onViewAllPlatform: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val entries = remember(row) { platformRowEntries(row) }
    if (entries.isEmpty()) return
    val title = stringResource(
        Res.string.streaming_platform_home_row_title,
        row.platform.displayName,
    )
    HomeCatalogRowSection(
        section = com.nuvio.app.features.home.HomeCatalogSection(
            key = "platform:${row.titleKey}",
            title = title,
            subtitle = row.platform.displayName,
            addonName = "",
            target = com.nuvio.app.features.catalog.CatalogTarget.Addon(
                manifestUrl = "",
                contentType = "movie",
                catalogId = "",
            ),
            items = entries,
        ),
        entries = entries,
        modifier = modifier.padding(bottom = 12.dp),
        sectionPadding = sectionPadding,
        onViewAllClick = onViewAllPlatform,
        watchedKeys = watchedKeys,
        fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
        onPosterClick = onPosterClick,
        onPosterLongClick = onPosterLongClick,
        indicateStreamAvailability = true,
    )
}

private fun platformRowEntries(row: StreamingPlatformHomeRow): List<MetaPreview> {
    val fromCw = row.continueWatching.map { it.toPlatformShelfPreview() }
    val seen = fromCw.map { it.stableKey() }.toMutableSet()
    val merged = fromCw.toMutableList()
    row.highlights.forEach { preview ->
        if (seen.add(preview.stableKey())) merged.add(preview)
    }
    return merged
}

private fun ContinueWatchingItem.toPlatformShelfPreview(): MetaPreview =
    MetaPreview(
        id = parentMetaId.ifBlank { videoId },
        type = parentMetaType,
        name = title,
        poster = poster ?: imageUrl,
        banner = background,
        logo = logo,
        description = subtitle,
        rawPosterUrl = rawPosterUrl,
        rawLandscapePosterUrl = rawBackgroundUrl,
    )