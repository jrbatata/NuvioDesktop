package com.nuvio.app.features.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.NuvioShelfSection
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.stableKey
import com.nuvio.app.features.tmdb.TmdbEntityMediaType
import com.nuvio.app.features.tmdb.TmdbMetadataService
import com.nuvio.app.features.tmdb.TmdbSettingsRepository
import com.nuvio.app.features.watching.application.WatchingState
import com.nuvio.app.isDesktop
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.hero_rank_movie
import nuvio.composeapp.generated.resources.hero_rank_series
import nuvio.composeapp.generated.resources.home_top10_movies
import nuvio.composeapp.generated.resources.home_top10_series
import org.jetbrains.compose.resources.stringResource

/** What is most watched today, in order. Empty while TMDB is off or unreachable. */
internal data class HomeTopTen(
    val movies: List<MetaPreview> = emptyList(),
    val series: List<MetaPreview> = emptyList(),
)

@Composable
internal fun rememberHomeTopTen(): HomeTopTen {
    if (!isDesktop) return remember { HomeTopTen() }
    val settings by remember {
        TmdbSettingsRepository.ensureLoaded()
        TmdbSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val topTen by produceState(HomeTopTen(), settings) {
        value = HomeTopTen(
            movies = TmdbMetadataService.trendingTop10(TmdbEntityMediaType.MOVIE),
            series = value.series,
        )
        value = value.copy(series = TmdbMetadataService.trendingTop10(TmdbEntityMediaType.TV))
    }
    return topTen
}

/** "#1 in movies today", or null when the title is not ranked. */
@Composable
internal fun HomeTopTen.rankText(item: MetaPreview): String? {
    fun List<MetaPreview>.rankOf(): Int = indexOfFirst {
        it.id == item.id || (it.type == item.type && it.name.equals(item.name, ignoreCase = true))
    }
    val movie = movies.rankOf()
    if (movie >= 0) return stringResource(Res.string.hero_rank_movie, movie + 1)
    val series = series.rankOf()
    if (series >= 0) return stringResource(Res.string.hero_rank_series, series + 1)
    return null
}

@Composable
internal fun HomeTopTenSection(
    items: List<MetaPreview>,
    series: Boolean,
    sectionPadding: Dp,
    watchedKeys: Set<String>,
    fullyWatchedSeriesKeys: Set<String>,
    onPosterClick: ((MetaPreview) -> Unit)?,
    onPosterLongClick: ((MetaPreview) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val ranks = remember(items) { items.withIndex().associate { (index, item) -> item.stableKey() to index + 1 } }
    NuvioShelfSection(
        title = stringResource(if (series) Res.string.home_top10_series else Res.string.home_top10_movies),
        entries = items,
        modifier = modifier,
        headerHorizontalPadding = sectionPadding,
        rowContentPadding = PaddingValues(horizontal = sectionPadding),
        key = { it.stableKey() },
    ) { item ->
        RankedSlot(rank = ranks[item.stableKey()] ?: 1) {
            HomePosterCard(
                item = item,
                isWatched = WatchingState.isPosterWatched(
                    watchedKeys = watchedKeys,
                    item = item,
                    fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
                ),
                onClick = onPosterClick?.let { { it(item) } },
                onLongClick = onPosterLongClick?.let { { it(item) } },
            )
        }
    }
}

/** Puts an outlined position number behind the left edge of a card. */
@Composable
private fun RankedSlot(rank: Int, content: @Composable () -> Unit) {
    Box {
        Text(
            text = rank.toString(),
            style = TextStyle(
                fontSize = 128.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-8).sp,
                drawStyle = Stroke(width = 4f),
            ),
            color = Color.White.copy(alpha = 0.55f),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.align(Alignment.CenterStart),
        )
        Box(modifier = Modifier.padding(start = if (rank < 10) 58.dp else 116.dp)) { content() }
    }
}
