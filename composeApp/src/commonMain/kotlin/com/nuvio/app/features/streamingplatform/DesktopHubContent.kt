package com.nuvio.app.features.streamingplatform

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.core.ui.DesktopTopMenuHeight
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import com.nuvio.app.core.ui.NuvioShelfSection
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.components.CardMorphEasing
import com.nuvio.app.features.home.components.HeroActionButton
import com.nuvio.app.features.home.components.HomePosterCard
import com.nuvio.app.features.home.components.homeSectionHorizontalPaddingForWidth
import com.nuvio.app.features.home.stableKey
import com.nuvio.app.features.tmdb.TmdbEntityMediaType
import com.nuvio.app.features.tmdb.TmdbEntityRail
import com.nuvio.app.features.tmdb.TmdbEntityRailType
import com.nuvio.app.features.tmdb.originalTmdbImageUrl
import kotlinx.coroutines.delay
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val FEATURED_COUNT = 8
private const val FEATURED_INTERVAL_MS = 10_000L

/** The TV order: movies and series alternate, from popular to best rated. */
private val RailOrder = listOf(TmdbEntityRailType.POPULAR, TmdbEntityRailType.RECENT, TmdbEntityRailType.TOP_RATED)
    .flatMap { type -> listOf(TmdbEntityMediaType.MOVIE to type, TmdbEntityMediaType.TV to type) }

internal fun hubRailsInOrder(rails: List<TmdbEntityRail>): List<TmdbEntityRail> =
    RailOrder.mapNotNull { (media, type) -> rails.firstOrNull { it.mediaType == media && it.railType == type } }

internal fun hubFeatured(rails: List<TmdbEntityRail>): List<MetaPreview> {
    val first = rails.getOrNull(0)?.items.orEmpty()
    val second = rails.getOrNull(1)?.items.orEmpty()
    return (0 until maxOf(first.size, second.size))
        .flatMap { listOfNotNull(first.getOrNull(it), second.getOrNull(it)) }
        .filter { !it.banner.isNullOrBlank() }
        .distinctBy { it.stableKey() }
        .take(FEATURED_COUNT)
}

@Composable
internal fun DesktopHubContent(
    platform: StreamingPlatformDefinition,
    rails: List<TmdbEntityRail>,
    onOpenMeta: (MetaPreview) -> Unit,
    addonCatalogs: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val ordered = remember(rails) { hubRailsInOrder(rails) }
    val featured = remember(ordered) { hubFeatured(ordered) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val padding = homeSectionHorizontalPaddingForWidth(maxWidth.value)
        val heroHeight = (maxHeight * 0.72f).coerceIn(420.dp, 720.dp)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = if (featured.isEmpty()) DesktopTopMenuHeight else 0.dp,
                bottom = 64.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            if (featured.isNotEmpty()) {
                item(key = "hero") {
                    HubHero(
                        platform = platform,
                        items = featured,
                        onOpen = onOpenMeta,
                        horizontalPadding = padding,
                        modifier = Modifier.fillMaxWidth().height(heroHeight),
                    )
                }
            }
            items(ordered, key = { "${it.railType}_${it.mediaType}" }) { rail ->
                NuvioShelfSection(
                    title = stringResource(rail.hubTitle),
                    entries = rail.items,
                    headerHorizontalPadding = padding,
                    rowContentPadding = PaddingValues(horizontal = padding),
                    itemSpacing = 16.dp,
                    key = { it.stableKey() },
                ) { item ->
                    HomePosterCard(
                        item = item,
                        useLandscapeBackdropMode = true,
                        onClick = { onOpenMeta(item) },
                    )
                }
            }
            if (addonCatalogs != null) item(key = "addons") { addonCatalogs() }
        }
    }
}

private val TmdbEntityRail.hubTitle
    get() = when (mediaType) {
        TmdbEntityMediaType.MOVIE -> when (railType) {
            TmdbEntityRailType.POPULAR -> Res.string.hub_row_popular_movies
            TmdbEntityRailType.RECENT -> Res.string.hub_row_recent_movies
            TmdbEntityRailType.TOP_RATED -> Res.string.hub_row_top_movies
        }
        TmdbEntityMediaType.TV -> when (railType) {
            TmdbEntityRailType.POPULAR -> Res.string.hub_row_popular_series
            TmdbEntityRailType.RECENT -> Res.string.hub_row_recent_series
            TmdbEntityRailType.TOP_RATED -> Res.string.hub_row_top_series
        }
    }

@Composable
private fun HubHero(
    platform: StreamingPlatformDefinition,
    items: List<MetaPreview>,
    onOpen: (MetaPreview) -> Unit,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    var index by rememberSaveable(platform.id) { mutableIntStateOf(0) }
    val current = index.coerceIn(0, items.lastIndex)
    LaunchedEffect(current, items.size) {
        if (items.size <= 1) return@LaunchedEffect
        delay(FEATURED_INTERVAL_MS)
        index = (current + 1) % items.size
    }
    val background = MaterialTheme.nuvio.colors.background
    val reduceAnimations = rememberPosterCardStyleUiState().reduceAnimations
    Box(modifier.clipToBounds()) {
        AnimatedContent(
            targetState = current,
            transitionSpec = {
                if (reduceAnimations) return@AnimatedContent fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                val direction = if (targetState > initialState) 1 else -1
                val spec = tween<IntOffset>(750, easing = CardMorphEasing)
                slideInHorizontally(spec) { direction * it } togetherWith
                    slideOutHorizontally(spec) { -direction * it / 4 } + fadeOut(tween(750), targetAlpha = 0.3f)
            },
            label = "hubHeroBackdrop",
        ) { slide ->
            AsyncImage(
                model = originalTmdbImageUrl(items[slide].banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to background.copy(alpha = 0.95f),
                        0.45f to background.copy(alpha = 0.55f),
                        0.75f to Color.Transparent,
                    ),
                )
                .background(Brush.verticalGradient(0.5f to Color.Transparent, 1f to background)),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = horizontalPadding, bottom = 20.dp)
                .fillMaxWidth(0.46f)
                .widthIn(max = 620.dp),
        ) {
            AnimatedContent(
                targetState = current,
                transitionSpec = { fadeIn(if (reduceAnimations) tween(200) else tween(420, delayMillis = 200)) togetherWith fadeOut(tween(160)) },
                label = "hubHeroText",
            ) { slide -> HubHeroText(platform, items[slide]) }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HeroActionButton(
                    id = "hub_hero_play",
                    icon = Icons.Default.PlayArrow,
                    label = stringResource(Res.string.hero_watch),
                    showLabel = true,
                    idleColor = Color.White.copy(alpha = 0.18f),
                    onClick = { onOpen(items[current]) },
                )
                if (items.size > 1) {
                    HeroActionButton(
                        id = "hub_hero_next",
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        label = stringResource(Res.string.hero_next_feature),
                        idleColor = Color.Transparent,
                        onClick = { index = (current + 1) % items.size },
                    )
                }
            }
        }
        if (items.size > 1) {
            Row(
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = horizontalPadding, bottom = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.indices.forEach { dot ->
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .clickable { index = dot }
                            .padding(horizontal = 4.dp, vertical = 9.dp)
                            .size(width = if (dot == current) 18.dp else 6.dp, height = 6.dp)
                            .clip(CircleShape)
                            .background(if (dot == current) Color.White else Color.White.copy(alpha = 0.28f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun HubHeroText(platform: StreamingPlatformDefinition, item: MetaPreview) {
    val isSeries = item.type.equals("series", true) || item.type.equals("tv", true)
    val facts = listOfNotNull(
        stringResource(if (isSeries) Res.string.hero_type_series else Res.string.hero_type_movie),
        item.releaseInfo?.takeIf { it.isNotBlank() }?.take(4),
        item.imdbRating?.takeIf { it.isNotBlank() && it != "0.0" }?.let { "★ $it" },
    ).joinToString(" · ")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Image(
            painter = painterResource(platform.id.logo),
            contentDescription = platform.displayName,
            contentScale = ContentScale.Fit,
            alignment = Alignment.CenterStart,
            modifier = Modifier.size(platform.id.logoSize * 1.5f),
        )
        Text(
            text = item.name,
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.nuvio.colors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = facts,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.nuvio.colors.textPrimary,
        )
        item.description?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.nuvio.colors.textSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun DesktopHubEmpty(
    platform: StreamingPlatformDefinition,
    message: String?,
    onRetry: () -> Unit,
    addonCatalogs: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(top = DesktopTopMenuHeight, start = 32.dp, end = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(Res.string.hub_empty_title, platform.displayName),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.nuvio.colors.textPrimary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message ?: stringResource(Res.string.hub_empty_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.nuvio.colors.textSecondary,
        )
        Spacer(Modifier.height(24.dp))
        HeroActionButton(
            id = "hub_retry",
            icon = Icons.Default.Refresh,
            label = stringResource(Res.string.hub_retry),
            showLabel = true,
            idleColor = Color.White.copy(alpha = 0.18f),
            onClick = onRetry,
        )
        if (addonCatalogs != null) {
            Spacer(Modifier.height(24.dp))
            addonCatalogs()
        }
    }
}
