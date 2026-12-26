package com.nuvio.app.features.home.components

import com.nuvio.app.core.ui.PosterCardStyleRepository
import com.nuvio.app.core.ui.HeroBanner
import com.nuvio.app.core.ui.HeroTextArea
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Info
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import com.nuvio.app.controller.ControllerFocusEngine
import com.nuvio.app.controller.rememberIsControllerNavigationActive
import com.nuvio.app.core.ui.DesktopTopMenuHeight
import com.nuvio.app.features.library.LocalLibraryMembershipLookup
import com.nuvio.app.features.streamingplatform.resolveStreamingPlatformWatchRegion
import com.nuvio.app.features.tmdb.TmdbMetadataService
import androidx.compose.animation.animateContentSize
import com.nuvio.app.controller.ControllerFocusZone
import com.nuvio.app.controller.controllerFocusable
import com.nuvio.app.core.ui.NuvioDesktopAnimation
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.stopScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.isDesktop
import com.nuvio.app.core.build.AppFeaturePolicy
import com.nuvio.app.core.build.TrailerPlaybackMode
import com.nuvio.app.core.ui.LocalScreenActive
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.features.trailer.TrailerPlaybackSource
import com.nuvio.app.core.ui.FullscreenActionButton
import com.nuvio.app.core.ui.DesktopBackdropVerticalBias
import com.nuvio.app.core.ui.DesktopHeroTopFadeHeight
import com.nuvio.app.core.ui.desktopHeroGradients
import com.nuvio.app.core.ui.heroBackgroundScrollScale
import com.nuvio.app.core.ui.heroDesktopBackgroundScrollTranslationY
import com.nuvio.app.core.ui.heroScrollFade
import com.nuvio.app.core.ui.heroScrollOffsetPx
import com.nuvio.app.core.ui.NuvioDesktopImageScaling
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.nuvioFocusBorder
import com.nuvio.app.core.ui.isFullscreenActionSupported
import com.nuvio.app.core.ui.heroStretchHeight
import com.nuvio.app.core.ui.featherArtwork
import com.nuvio.app.core.ui.ScreenActivityEffect
import com.nuvio.app.core.ui.heroStretchZoom
import com.nuvio.app.core.ui.nuvioHorizontalScrollBleed
import com.nuvio.app.core.ui.ultrawideViewportProgress
import com.nuvio.app.core.ui.verticalBarWidth
import com.nuvio.app.core.ui.centeredVerticalBarPadding
import com.nuvio.app.core.ui.withVerticalBar
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.stableKey
import com.nuvio.app.features.tmdb.originalTmdbImageUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.time.TimeSource

private const val HERO_BACKGROUND_PARALLAX = 0.055f
private const val HERO_BACKGROUND_SCALE = 1.14f
private const val HERO_CONTENT_PARALLAX = 0.18f
private const val HERO_SCROLL_PARALLAX = 0.3f
private const val HERO_SWIPE_THRESHOLD_FRACTION = 0.16f
private const val HERO_SWIPE_VELOCITY_THRESHOLD = 300f
private val HERO_AUTO_SCROLL_INTERVAL_MS = if (isDesktop) 10_000L else 8_000L
private const val HERO_TRAILER_START_DELAY_MS = 800L
private const val HERO_TRAILER_VISIBLE_SCROLL_FRACTION = 0.35f
private const val MOBILE_HERO_VIEWPORT_RATIO = 0.82f
private const val MOBILE_HERO_MIN_HEIGHT_DP = 360f
private const val MOBILE_HERO_MAX_HEIGHT_DP = 760f
private const val ULTRAWIDE_HERO_VIEWPORT_HEIGHT_RATIO = 1f
private const val DESKTOP_HERO_ULTRAWIDE_HORIZONTAL_PADDING_DP = 120f
private const val DESKTOP_HERO_ULTRAWIDE_BOTTOM_PADDING_DP = 192f
private const val DESKTOP_HERO_BOTTOM_FADE_HEIGHT_DP = 300f
/** The banner's text ends here, as on TV; below it only the first row shows. */
private const val DESKTOP_HERO_VIEWPORT_RATIO = 0.8f
private val DesktopHeroTextWidth = 400.dp
/** Logo, facts, synopsis, rank and buttons together. */
private val DesktopHeroTextHeight = 300.dp

internal data class HomeHeroLayout(
    val isTablet: Boolean,
    val heroHeight: Dp,
    val contentMaxWidth: Dp,
    val contentContainerMaxWidth: Dp,
    val contentWidthFraction: Float,
    val contentHorizontalPadding: Dp,
    val contentVerticalPadding: Dp,
    val topFadeHeight: Dp,
    val bottomFadeHeight: Dp,
    val logoWidthFraction: Float,
    val backgroundMotionStrength: Float,
    val backdropHeight: Dp = heroHeight,
)

@Composable
internal fun HomeHeroSection(
    items: List<MetaPreview>,
    modifier: Modifier = Modifier,
    viewportHeight: Dp? = null,
    mobileBelowSectionHeightHint: Dp? = null,
    sectionPadding: Dp? = null,
    listState: LazyListState? = null,
    stretchPx: () -> Float = { 0f },
    showImdbRating: Boolean = true,
    showMdbListRatings: Boolean = false,
    backdrop: HomeBackdropState? = null,
    ratingOrder: List<String> = emptyList(),
    onItemClick: ((MetaPreview) -> Unit)? = null,
    desktopActions: DesktopHeroActions? = null,
) {
    if (items.isEmpty()) return

    val pagerState = backdrop?.pagerState ?: rememberHomeHeroPagerState(items.size)
    val coroutineScope = rememberCoroutineScope()
    var pagerDragActive by remember { mutableStateOf(false) }
    var heroTrailerActive by remember { mutableStateOf(false) }
    val autoScrollPage = pagerState.settledPage

    LaunchedEffect(pagerState) {
        pagerState.scrollToPage(pagerState.currentPage)
    }

    ScreenActivityEffect(pagerState) { active ->
        if (!active) {
            pagerState.stopScroll(MutatePriority.PreventUserInput)
            pagerState.scrollToPage(pagerState.currentPage)
        }
    }

    ScreenActivityEffect(autoScrollPage, items.size, heroTrailerActive) { active ->
        // The banner stays on its title while that title's trailer is loading or playing.
        if (!active || items.size <= 1 || heroTrailerActive) return@ScreenActivityEffect
        delay(HERO_AUTO_SCROLL_INTERVAL_MS)
        while (
            pagerState.isScrollInProgress ||
            listState?.isScrollInProgress == true ||
            (listState != null && listState.firstVisibleItemIndex > 0)
        ) {
            delay(250L)
        }

        val nextPage = pagerState.currentPage + 1
        pagerState.slideToPage(nextPage)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .homeHeroPagerGesture(
                pagerState = pagerState,
                itemCount = items.size,
                coroutineScope = coroutineScope,
                onDragActiveChange = { pagerDragActive = it },
            )
            .then(
                if (isDesktop) {
                    Modifier
                } else {
                    Modifier.clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                },
            ),
    ) {
        val layout = homeHeroLayout(
            maxWidthDp = maxWidth.value,
            viewportHeightDp = viewportHeight?.value,
            mobileBelowSectionHeightHintDp = mobileBelowSectionHeightHint?.value,
            preferDesktopLayout = isDesktop,
        )
        val heroWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val heroHeightPx = with(LocalDensity.current) { layout.heroHeight.toPx() }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heroStretchHeight(layout.heroHeight, stretchPx),
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = false,
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(modifier = Modifier.fillMaxSize())
            }

            if (isDesktop) {
                DesktopHomeHeroFrame(
                    items = items,
                    pagerState = pagerState,
                    backdrop = backdrop,
                    listState = listState,
                    layout = layout,
                    heroWidthPx = heroWidthPx,
                    heroHeightPx = heroHeightPx,
                    stretchPx = stretchPx,
                    includePagerNeighbors = pagerDragActive,
                    // The text starts where the rows below it start.
                    contentHorizontalPadding = sectionPadding ?: layout.contentHorizontalPadding,
                    coroutineScope = coroutineScope,
                    actions = desktopActions,
                    onTrailerActiveChange = { heroTrailerActive = it },
                )
            } else {
                DefaultHomeHeroFrame(
                    items = items,
                    pagerState = pagerState,
                    listState = listState,
                    layout = layout,
                    heroWidthPx = heroWidthPx,
                    heroHeightPx = heroHeightPx,
                    stretchPx = stretchPx,
                    includePagerNeighbors = pagerDragActive,
                    coroutineScope = coroutineScope,
                    showImdbRating = showImdbRating,
                    showMdbListRatings = showMdbListRatings,
                    ratingOrder = ratingOrder,
                    onItemClick = onItemClick,
                )
            }
        }
    }
}

@Composable
private fun HeroBackgroundLayers(
    items: List<MetaPreview>,
    pagerState: PagerState,
    listState: LazyListState?,
    layout: HomeHeroLayout,
    heroWidthPx: Float,
    heroHeightPx: Float,
    stretchPx: () -> Float,
    includePagerNeighbors: Boolean,
    /** Set on desktop, where the banner is framed around the text. */
    textArea: HeroTextArea? = null,
    backdrop: HomeBackdropState? = null,
) {
    val desktopFrame = textArea != null
    val parallax = heroParallax(HERO_BACKGROUND_PARALLAX)
    val layerPages = rememberHeroLayerPages(
        pagerState = pagerState,
        itemCount = items.size,
        includePagerNeighbors = includePagerNeighbors,
    )

    val backgroundMotionStrength = if (desktopFrame) layout.backgroundMotionStrength else 1f
    layerPages.forEach { page ->
        key(page) {
            val item = items[page % items.size]
            val imageUrl = item.banner ?: item.poster
            var image by remember(imageUrl) { mutableStateOf<coil3.Image?>(null) }
            if (backdrop?.enabled == true && !imageUrl.isNullOrBlank()) {
                val visible by remember(pagerState, page) {
                    derivedStateOf { abs(heroPageOffset(pagerState, page)) < 1f }
                }
                if (visible) {
                    LaunchedEffect(backdrop, imageUrl, image) {
                        image?.let { backdrop.prepare(imageUrl, it) }
                    }
                }
            }
            val backgroundModifier = if (desktopFrame) {
                Modifier
                    .fillMaxSize()
                    .heroStretchZoom { stretchPx() * backgroundMotionStrength }
            } else {
                Modifier
                    .fillMaxWidth()
                    .height(layout.heroHeight)
                    .heroStretchZoom(stretchPx)
            }
            Box(
                modifier = backgroundModifier
                    .graphicsLayer {
                        val pageOffset = heroPageOffset(pagerState, page)
                        val scrollOffsetPx = heroScrollOffsetPx(listState, heroHeightPx)
                        val scrollScale = if (desktopFrame) {
                            1f + (heroBackgroundScrollScale(scrollOffsetPx) - 1f) * backgroundMotionStrength
                        } else {
                            heroBackgroundScrollScale(scrollOffsetPx)
                        }

                        alpha = heroPageVisibility(pageOffset)
                        translationX = -pageOffset * heroWidthPx * parallax
                        translationY = if (desktopFrame) {
                            heroDesktopBackgroundScrollTranslationY(scrollOffsetPx) * backgroundMotionStrength
                        } else {
                            heroBackgroundScrollTranslationY(scrollOffsetPx)
                        }
                        val baseScale = if (desktopFrame) 1f else HERO_BACKGROUND_SCALE
                        scaleX = baseScale * scrollScale
                        scaleY = baseScale * scrollScale
                    },
            ) {
                if (textArea != null) {
                    HeroBanner(
                        url = imageUrl,
                        textArea = textArea,
                        contentDescription = item.name,
                        onLoaded = { image = it },
                        onError = { if (backdrop?.enabled == true && imageUrl != null) backdrop.failed(imageUrl) },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        desktopAnimation = NuvioDesktopAnimation.Always,
                        modifier = Modifier.fillMaxSize(),
                        alignment = if (layout.isTablet) Alignment.TopCenter else Alignment.Center,
                        contentScale = ContentScale.Crop,
                        desktopImageScaling = NuvioDesktopImageScaling.Disabled,
                    )
                }
            }
        }
    }
}

/**
 * Plays the settled banner title's trailer over its backdrop, under the banner's gradients.
 * The trailer is dropped as soon as the banner is paged, scrolled mostly out of view, or its screen is covered.
 * While one title plays, the next title's trailer is looked up so it can start without the lookup wait.
 */
@Composable
private fun HomeHeroTrailerLayer(
    items: List<MetaPreview>,
    pagerState: PagerState,
    listState: LazyListState?,
    heroHeightPx: Float,
    muted: Boolean,
    onActiveChange: (Boolean) -> Unit,
    onPlayingChange: (Boolean) -> Unit,
) {
    val enabled = AppFeaturePolicy.trailerPlaybackMode == TrailerPlaybackMode.IN_APP &&
        rememberPosterCardStyleUiState().homeHeroTrailerEnabled
    DisposableEffect(Unit) {
        onDispose {
            onActiveChange(false)
            onPlayingChange(false)
        }
    }
    if (!enabled) {
        LaunchedEffect(Unit) {
            onActiveChange(false)
            onPlayingChange(false)
        }
        return
    }

    val screenActive = LocalScreenActive.current
    val item = items[pagerState.settledPage % items.size]
    val nextItem = items[(pagerState.settledPage + 1) % items.size]
    val bannerAtRest by remember(pagerState, listState, heroHeightPx) {
        derivedStateOf {
            !pagerState.isScrollInProgress &&
                pagerState.currentPage == pagerState.settledPage &&
                heroScrollOffsetPx(listState, heroHeightPx) < heroHeightPx * HERO_TRAILER_VISIBLE_SCROLL_FRACTION
        }
    }
    val canPlay = screenActive && bannerAtRest
    var source by remember(item.type, item.id) { mutableStateOf(HomeHeroTrailerSources.cached(item)) }
    var resolving by remember(item.type, item.id) { mutableStateOf(false) }
    var finished by remember(item.type, item.id) { mutableStateOf(false) }

    LaunchedEffect(item.type, item.id, canPlay) {
        if (!canPlay || finished) return@LaunchedEffect
        if (source == null) {
            delay(HERO_TRAILER_START_DELAY_MS)
            resolving = true
            try {
                val resolved = HomeHeroTrailerSources.resolve(item)
                source = resolved
                if (resolved == null) finished = true
            } finally {
                resolving = false
            }
        }
        if (nextItem.id != item.id || nextItem.type != item.type) {
            HomeHeroTrailerSources.resolve(nextItem)
        }
    }

    val active = canPlay && !finished && (resolving || source != null)
    val playing = canPlay && !finished && source != null
    LaunchedEffect(active) { onActiveChange(active) }
    LaunchedEffect(playing) { onPlayingChange(playing) }

    if (canPlay && !finished) {
        HomePosterHoverTrailer(
            playbackSource = source,
            soundEnabled = !muted,
            startPositionSeconds = 0,
            modifier = Modifier.fillMaxSize(),
            onFinished = { finished = true },
        )
    }
}

/** Trailer lookups for banner titles, kept for a while so a title that comes round again starts at once. */
private object HomeHeroTrailerSources {
    private const val MAX_AGE_MS = 30L * 60L * 1000L
    private val entries = mutableMapOf<String, Pair<TimeSource.Monotonic.ValueTimeMark, TrailerPlaybackSource>>()

    fun cached(item: MetaPreview): TrailerPlaybackSource? {
        val (storedAt, source) = entries[key(item)] ?: return null
        if (storedAt.elapsedNow().inWholeMilliseconds > MAX_AGE_MS) {
            entries.remove(key(item))
            return null
        }
        return source
    }

    suspend fun resolve(item: MetaPreview): TrailerPlaybackSource? {
        cached(item)?.let { return it }
        val resolved = resolveHomePosterHoverTrailerPlaybackSource(item) ?: return null
        entries[key(item)] = TimeSource.Monotonic.markNow() to resolved
        return resolved
    }

    private fun key(item: MetaPreview): String = "${item.type}:${item.id}"
}

@Composable
private fun HomeHeroTrailerMuteButton(
    muted: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        onClick = onToggle,
        modifier = modifier.size(48.dp),
        shape = CircleShape,
        color = colorScheme.surfaceVariant.copy(alpha = 0.82f),
        contentColor = colorScheme.onSurface,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (muted) {
                    Icons.AutoMirrored.Rounded.VolumeOff
                } else {
                    Icons.AutoMirrored.Rounded.VolumeUp
                },
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun HeroContentLayers(
    items: List<MetaPreview>,
    pagerState: PagerState,
    layout: HomeHeroLayout,
    heroWidthPx: Float,
    showImdbRating: Boolean,
    showMdbListRatings: Boolean,
    ratingOrder: List<String>,
    includePagerNeighbors: Boolean,
) {
    val parallax = heroParallax(HERO_CONTENT_PARALLAX)
    val layerPages = rememberHeroLayerPages(
        pagerState = pagerState,
        itemCount = items.size,
        includePagerNeighbors = includePagerNeighbors,
    )

    layerPages.forEach { page ->
        val item = items[page % items.size]
        key(item.stableKey()) {
            Box(
                modifier = Modifier.graphicsLayer {
                    val pageOffset = heroPageOffset(pagerState, page)

                    alpha = heroPageVisibility(pageOffset)
                    translationX = -pageOffset * heroWidthPx * parallax
                },
            ) {
                HeroContentBlock(
                    item = item,
                    layout = layout,
                    showImdbRating = showImdbRating,
                    showMdbListRatings = showMdbListRatings,
                    ratingOrder = ratingOrder,
                )
            }
        }
    }
}

@Composable
private fun rememberHeroLayerPages(
    pagerState: PagerState,
    itemCount: Int,
    includePagerNeighbors: Boolean,
): List<Int> {
    if (itemCount <= 0) return emptyList()

    val currentPage = pagerState.currentPage
    val includeNeighbors = includePagerNeighbors || pagerState.isScrollInProgress
    return remember(currentPage, includeNeighbors, itemCount) {
        heroLayerPages(
            currentPage = currentPage,
            pageCount = pagerState.pageCount,
            includeNeighbors = includeNeighbors,
        )
    }
}

private fun heroLayerPages(
    currentPage: Int,
    pageCount: Int,
    includeNeighbors: Boolean,
): List<Int> {
    if (!includeNeighbors || pageCount == 1) return listOf(currentPage)

    val neighbors = listOf(currentPage - 1, currentPage + 1)
        .map { page -> page.coerceIn(0, pageCount - 1) }
        .filter { page -> page != currentPage }
        .distinct()
    return neighbors + currentPage
}

@Composable
private fun HeroDesktopContentLayers(
    items: List<MetaPreview>,
    pagerState: PagerState,
    heroWidthPx: Float,
    actions: DesktopHeroActions,
    onNext: (() -> Unit)?,
    includePagerNeighbors: Boolean,
) {
    val parallax = heroParallax(HERO_CONTENT_PARALLAX)
    val layerPages = rememberHeroLayerPages(
        pagerState = pagerState,
        itemCount = items.size,
        includePagerNeighbors = includePagerNeighbors,
    )

    layerPages.forEach { page ->
        key(page) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val pageOffset = heroPageOffset(pagerState, page)

                        alpha = heroPageVisibility(pageOffset)
                        translationX = -pageOffset * heroWidthPx * parallax
                    },
            ) {
                DesktopHeroContentBlock(
                    item = items[page % items.size],
                    actions = actions,
                    onNext = onNext,
                )
            }
        }
    }
}

@Composable
private fun DefaultHomeHeroFrame(
    items: List<MetaPreview>,
    pagerState: PagerState,
    listState: LazyListState?,
    layout: HomeHeroLayout,
    heroWidthPx: Float,
    heroHeightPx: Float,
    stretchPx: () -> Float,
    includePagerNeighbors: Boolean,
    coroutineScope: CoroutineScope,
    showImdbRating: Boolean,
    showMdbListRatings: Boolean,
    ratingOrder: List<String>,
    onItemClick: ((MetaPreview) -> Unit)?,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                enabled = onItemClick != null,
                onClickLabel = stringResource(Res.string.home_view_details),
            ) {
                onItemClick?.invoke(currentHeroItem(items, pagerState))
            },
    ) {
        HeroBackgroundLayers(
            items = items,
            pagerState = pagerState,
            listState = listState,
            layout = layout,
            heroWidthPx = heroWidthPx,
            heroHeightPx = heroHeightPx,
            stretchPx = stretchPx,
            includePagerNeighbors = includePagerNeighbors,
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.02f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.12f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.34f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                        ),
                    ),
                ),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(layout.bottomFadeHeight)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0f),
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    if (layout.isTablet) {
                        PaddingValues(horizontal = layout.contentHorizontalPadding).withVerticalBar()
                    } else {
                        centeredVerticalBarPadding(layout.contentHorizontalPadding)
                    },
                )
                .padding(vertical = layout.contentVerticalPadding),
            horizontalAlignment = if (layout.isTablet) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(layout.contentWidthFraction)
                    .widthIn(max = layout.contentMaxWidth),
                contentAlignment = Alignment.BottomStart,
            ) {
                HeroContentLayers(
                    items = items,
                    pagerState = pagerState,
                    layout = layout,
                    heroWidthPx = heroWidthPx,
                    showImdbRating = showImdbRating,
                    showMdbListRatings = showMdbListRatings,
                    ratingOrder = ratingOrder,
                    includePagerNeighbors = includePagerNeighbors,
                )
            }

            HeroPageIndicatorRow(
                itemCount = items.size,
                pagerState = pagerState,
                coroutineScope = coroutineScope,
                modifier = Modifier.padding(top = if (layout.isTablet) 14.dp else 12.dp),
            )
        }
    }
}

@Composable
private fun DesktopHomeHeroFrame(
    items: List<MetaPreview>,
    pagerState: PagerState,
    backdrop: HomeBackdropState?,
    listState: LazyListState?,
    layout: HomeHeroLayout,
    heroWidthPx: Float,
    heroHeightPx: Float,
    stretchPx: () -> Float,
    includePagerNeighbors: Boolean,
    contentHorizontalPadding: Dp,
    coroutineScope: CoroutineScope,
    actions: DesktopHeroActions?,
    onTrailerActiveChange: (Boolean) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val space = NuvioTokens.Space
    val backgroundColor = { backdrop?.color?.value ?: colorScheme.background }
    var heroTrailerMuted by rememberSaveable { mutableStateOf(true) }
    var heroTrailerPlaying by remember { mutableStateOf(false) }
    val textArea = with(LocalDensity.current) {
        val width = heroWidthPx.toDp()
        val bottom = layout.heroHeight - layout.contentVerticalPadding
        HeroTextArea(
            end = (contentHorizontalPadding + DesktopHeroTextWidth) / width,
            top = (bottom - DesktopHeroTextHeight) / layout.backdropHeight,
            bottom = bottom / layout.backdropHeight,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nuvioHorizontalScrollBleed(PaddingValues(start = verticalBarWidth()))
            .wrapContentHeight(align = Alignment.Top, unbounded = true)
            .heroStretchHeight(layout.backdropHeight, stretchPx)
            .clipToBounds(),
    ) {
        fun scrollFade(): Float {
            if (layout.backdropHeight <= layout.heroHeight) return 0f
            return heroScrollFade(heroScrollOffsetPx(listState, heroHeightPx), heroHeightPx)
        }

        // The page colors stay behind; the banner dissolves into them on its own.
        Box(modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 1f - scrollFade() }) {
            HeroBackgroundLayers(
                items = items,
                pagerState = pagerState,
                listState = listState,
                layout = layout,
                heroWidthPx = heroWidthPx,
                heroHeightPx = heroHeightPx,
                stretchPx = stretchPx,
                includePagerNeighbors = includePagerNeighbors,
                textArea = textArea,
                backdrop = backdrop,
            )

            Box(
                modifier = Modifier.fillMaxSize().then(
                    // Video cannot be measured, so it brings a fixed shade and its own bottom fade.
                    if (heroTrailerPlaying) {
                        Modifier.featherArtwork().desktopHeroGradients(backgroundColor, layout.topFadeHeight)
                    } else {
                        Modifier
                    },
                ),
            ) {
                HomeHeroTrailerLayer(
                    items = items,
                    pagerState = pagerState,
                    listState = listState,
                    heroHeightPx = heroHeightPx,
                    muted = heroTrailerMuted,
                    onActiveChange = onTrailerActiveChange,
                    onPlayingChange = { heroTrailerPlaying = it },
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .widthIn(max = layout.contentContainerMaxWidth)
                .fillMaxWidth()
                .heroStretchHeight(layout.heroHeight, stretchPx)
                .clipToBounds(),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(
                        start = contentHorizontalPadding,
                        end = space.s32,
                        bottom = layout.contentVerticalPadding,
                    )
                    .fillMaxWidth(layout.contentWidthFraction)
                    .widthIn(max = layout.contentMaxWidth),
                contentAlignment = Alignment.BottomStart,
            ) {
                if (actions != null) {
                    HeroDesktopContentLayers(
                        items = items,
                        pagerState = pagerState,
                        heroWidthPx = heroWidthPx,
                        actions = actions,
                        onNext = if (items.size > 1) {
                            {
                                coroutineScope.launch { pagerState.slideToPage(pagerState.currentPage + 1) }
                                Unit
                            }
                        } else {
                            null
                        },
                        includePagerNeighbors = includePagerNeighbors,
                    )
                }
            }

            if (heroTrailerPlaying) {
                HomeHeroTrailerMuteButton(
                    muted = heroTrailerMuted,
                    onToggle = { heroTrailerMuted = !heroTrailerMuted },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(
                            top = DesktopTopMenuHeight + space.s8,
                            end = contentHorizontalPadding +
                                if (isFullscreenActionSupported) 48.dp + space.s12 else 0.dp,
                        ),
                )
            }

            if (isFullscreenActionSupported) {
                FullscreenActionButton(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(
                            top = DesktopTopMenuHeight + space.s8,
                            end = contentHorizontalPadding,
                        ),
                    buttonSize = 48.dp,
                    iconSize = 24.dp,
                    containerColor = colorScheme.surfaceVariant.copy(alpha = 0.82f),
                    contentColor = colorScheme.onSurface,
                )
            }

            HeroPageIndicatorRow(
                itemCount = items.size,
                pagerState = pagerState,
                coroutineScope = coroutineScope,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = space.s16)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun HeroPageIndicatorRow(
    itemCount: Int,
    pagerState: PagerState,
    coroutineScope: CoroutineScope,
    modifier: Modifier = Modifier,
) {
    if (itemCount <= 1) return

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(itemCount) { index ->
            val page = heroPageForItem(pagerState.currentPage, index, itemCount)
            val activeFraction = heroPageVisibility(pagerState, page)
            Box(
                modifier = Modifier
                    .nuvioFocusBorder(CircleShape, borderWidth = 2.dp)
                    .clickable {
                        coroutineScope.launch {
                            pagerState.slideToPage(heroPageForItem(pagerState.currentPage, index, itemCount))
                        }
                    }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onBackground)
                    .graphicsLayer {
                        alpha = 0.35f + (0.57f * activeFraction)
                    }
                    .width(8.dp + (24.dp * activeFraction))
                    .height(8.dp),
            )
        }
    }
}

internal fun heroPageForItem(currentPage: Int, itemIndex: Int, itemCount: Int): Int {
    val page = currentPage.toLong() - currentPage % itemCount + itemIndex
    return listOf(page - itemCount, page, page + itemCount)
        .filter { it in 0L until Int.MAX_VALUE.toLong() }
        .minBy { abs(it - currentPage) }
        .toInt()
}

private fun heroPageOffset(
    pagerState: PagerState,
    page: Int,
): Float = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction

/** Without the sideways movement, only the fade between two titles is left. */
@Composable
private fun heroParallax(strength: Float): Float =
    if (rememberPosterCardStyleUiState().reduceAnimations) 0f else strength

private suspend fun PagerState.slideToPage(page: Int) {
    if (PosterCardStyleRepository.uiState.value.reduceAnimations) {
        animateScrollToPage(page, animationSpec = tween(200))
    } else {
        animateScrollToPage(page)
    }
}

private fun heroPageVisibility(
    pagerState: PagerState,
    page: Int,
): Float = heroPageVisibility(heroPageOffset(pagerState, page))

private fun heroPageVisibility(pageOffset: Float): Float = (1f - abs(pageOffset)).coerceIn(0f, 1f)

private fun currentHeroItem(
    items: List<MetaPreview>,
    pagerState: PagerState,
): MetaPreview {
    val currentPage = pagerState.currentPage
    val currentVisiblePages = heroLayerPages(
        currentPage = currentPage,
        pageCount = pagerState.pageCount,
        includeNeighbors = true,
    )
    val selectedPage = currentVisiblePages.maxBy { page ->
        heroPageVisibility(pagerState, page)
    }
    return items[selectedPage % items.size]
}

@Composable
fun HomeHeroReservedSpace(
    modifier: Modifier = Modifier,
    viewportHeight: Dp? = null,
    mobileBelowSectionHeightHint: Dp? = null,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)),
    ) {
        val layout = homeHeroLayout(
            maxWidthDp = maxWidth.value,
            viewportHeightDp = viewportHeight?.value,
            mobileBelowSectionHeightHintDp = mobileBelowSectionHeightHint?.value,
            preferDesktopLayout = isDesktop,
        )

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(layout.heroHeight),
        )
    }
}

@Composable
private fun HeroContentBlock(
    item: MetaPreview,
    layout: HomeHeroLayout,
    showImdbRating: Boolean,
    showMdbListRatings: Boolean,
    ratingOrder: List<String>,
) {
    var logoLoadError by remember(item.type, item.id, item.logo) {
        mutableStateOf(false)
    }
    val logoUrl = item.logo?.takeIf { it.isNotBlank() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        horizontalAlignment = if (layout.isTablet) Alignment.Start else Alignment.CenterHorizontally,
    ) {
        if (logoUrl != null && !logoLoadError) {
            AsyncImage(
                model = logoUrl,
                contentDescription = item.name,
                modifier = Modifier
                    .fillMaxWidth(layout.logoWidthFraction)
                    .aspectRatio(2.6f),
                alignment = if (layout.isTablet) Alignment.CenterStart else Alignment.Center,
                contentScale = ContentScale.Fit,
                onError = { logoLoadError = true },
            )
        } else {
            Text(
                text = item.name,
                modifier = Modifier.fillMaxWidth(),
                style = if (layout.isTablet) {
                    MaterialTheme.typography.displaySmall
                } else {
                    MaterialTheme.typography.displaySmall
                },
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Black,
                textAlign = if (layout.isTablet) TextAlign.Start else TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HomeHeroMetaRows(
            item = item,
            isTablet = layout.isTablet,
            showImdbRating = showImdbRating,
            showMdbListRatings = showMdbListRatings,
            ratingOrder = ratingOrder,
        )
    }
}

/**
 * What the featured slide does on desktop. Same facts and buttons as the TV slide, at arm's length:
 * the type is a step larger and every control answers to the pointer as well as to the keyboard.
 */
internal class DesktopHeroActions(
    val canPlay: (MetaPreview) -> Boolean,
    val onPlay: (MetaPreview) -> Unit,
    val onToggleLibrary: (MetaPreview) -> Unit,
    val onDetails: (MetaPreview) -> Unit,
    val rankText: @Composable (MetaPreview) -> String?,
)

@Composable
private fun DesktopHeroContentBlock(
    item: MetaPreview,
    actions: DesktopHeroActions,
    onNext: (() -> Unit)?,
) {
    var logoLoadError by remember(item.type, item.id, item.logo) { mutableStateOf(false) }
    val logoUrl = item.logo?.takeIf { it.isNotBlank() }
    val isSeries = item.type.equals("series", true) || item.type.equals("tv", true)
    val typeText = stringResource(if (isSeries) Res.string.hero_type_series else Res.string.hero_type_movie)
    val facts = (listOf(typeText) + item.genres.take(2)).joinToString(" · ")
    val providerLogo by produceState<String?>(null, item.type, item.id) {
        value = TmdbMetadataService.primaryProviderLogo(
            mediaType = item.type,
            metaId = item.id,
            watchRegion = resolveStreamingPlatformWatchRegion(),
        )
    }

    Column(horizontalAlignment = Alignment.Start) {
        Box(
            modifier = Modifier.width(320.dp).height(132.dp),
            contentAlignment = Alignment.BottomStart,
        ) {
            if (logoUrl != null && !logoLoadError) {
                AsyncImage(
                    model = logoUrl,
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize(),
                    alignment = Alignment.BottomStart,
                    contentScale = ContentScale.Fit,
                    clipToBounds = false,
                    onError = { logoLoadError = true },
                )
            } else {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            providerLogo?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(24.dp).clip(CircleShape),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = facts,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = Color.White,
                maxLines = 1,
            )
            item.ageRating?.trim()?.takeIf { it.isNotEmpty() }?.let {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                        .padding(horizontal = 5.dp),
                )
            }
        }
        item.description?.takeIf { it.isNotBlank() }?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.66f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = DesktopHeroTextWidth),
            )
        }
        actions.rankText(item)?.let {
            Spacer(Modifier.height(10.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val canPlay = actions.canPlay(item)
            val inLibrary = LocalLibraryMembershipLookup.current.contains(item.id, item.type)
            HeroActionButton(
                id = "home_hero_play",
                icon = if (canPlay) Icons.Default.PlayArrow else Icons.Default.Settings,
                label = stringResource(if (canPlay) Res.string.hero_watch else Res.string.action_configure),
                showLabel = true,
                idleColor = Color.White.copy(alpha = 0.22f),
                onClick = { actions.onPlay(item) },
            )
            HeroActionButton(
                id = "home_hero_library",
                icon = if (inLibrary) Icons.Default.Check else Icons.Default.Add,
                label = stringResource(
                    if (inLibrary) Res.string.hero_remove_from_library else Res.string.hero_add_to_library,
                ),
                onClick = { actions.onToggleLibrary(item) },
            )
            HeroActionButton(
                id = "home_hero_view_details",
                icon = Icons.Outlined.Info,
                label = stringResource(Res.string.hero_more_info),
                onClick = { actions.onDetails(item) },
            )
            onNext?.let {
                HeroActionButton(
                    id = "home_hero_next",
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    label = stringResource(Res.string.hero_next_feature),
                    idleColor = Color.Transparent,
                    onClick = it,
                )
            }
        }
    }
}

/** A pill or a circle that turns white under the pointer or the keyboard. */
@Composable
internal fun HeroActionButton(
    id: String,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false,
    idleColor: Color = Color.Black.copy(alpha = 0.45f),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val navigating = rememberIsControllerNavigationActive()
    val groupKey = "home_hero"
    val focusedId by ControllerFocusEngine.focusedNodeId.collectAsState()
    val selected = if (navigating) focusedId == id else hovered
    val background by animateColorAsState(if (selected) Color.White else idleColor, tween(160))
    val tint = if (selected) Color.Black else Color.White
    Row(
        modifier = modifier
            .height(42.dp)
            .then(if (showLabel) Modifier.widthIn(min = 164.dp) else Modifier.width(42.dp))
            .controllerFocusable(
                id = id,
                zone = ControllerFocusZone.Content,
                groupKey = groupKey,
                shape = CircleShape,
                cornerRadius = 21.dp,
                selectLabel = label,
                hideFocusRing = true,
                onSelect = onClick,
            )
            .clip(CircleShape)
            .background(background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = label,
                role = Role.Button,
                onClick = onClick,
            )
            .then(if (showLabel) Modifier.padding(horizontal = 20.dp) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            icon,
            contentDescription = if (showLabel) null else label,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
        if (showLabel) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = tint,
                maxLines = 1,
            )
        }
    }
}

internal fun homeHeroLayout(
    maxWidthDp: Float,
    viewportHeightDp: Float? = null,
    mobileBelowSectionHeightHintDp: Float? = null,
    preferDesktopLayout: Boolean = false,
): HomeHeroLayout {
    if (preferDesktopLayout) {
        val heroHeight = desktopHeroHeight(
            maxWidthDp = maxWidthDp,
            viewportHeightDp = viewportHeightDp,
        )
        val ultrawideProgress = ultrawideViewportProgress(
            widthDp = maxWidthDp,
            heightDp = viewportHeightDp,
        )

        val standardHorizontalPadding = homeSectionHorizontalPaddingForWidth(maxWidthDp).value

        return HomeHeroLayout(
            isTablet = true,
            heroHeight = heroHeight,
            backdropHeight = maxOf(heroHeight, viewportHeightDp?.dp ?: heroHeight),
            contentMaxWidth = 760.dp,
            contentContainerMaxWidth = maxWidthDp.dp,
            contentWidthFraction = 0.58f,
            contentHorizontalPadding = lerp(
                start = standardHorizontalPadding,
                stop = DESKTOP_HERO_ULTRAWIDE_HORIZONTAL_PADDING_DP,
                fraction = ultrawideProgress,
            ).dp,
            contentVerticalPadding = lerp(
                start = 40f,
                stop = DESKTOP_HERO_ULTRAWIDE_BOTTOM_PADDING_DP,
                fraction = ultrawideProgress,
            ).dp,
            topFadeHeight = DesktopHeroTopFadeHeight,
            bottomFadeHeight = DESKTOP_HERO_BOTTOM_FADE_HEIGHT_DP.dp,
            logoWidthFraction = 0.74f,
            backgroundMotionStrength = 1f - ultrawideProgress,
        )
    }

    return when {
        maxWidthDp >= 1200f -> HomeHeroLayout(
            isTablet = true,
            heroHeight = (maxWidthDp * 0.42f).dp.coerceIn(360.dp, 440.dp),
            contentMaxWidth = 640.dp,
            contentContainerMaxWidth = maxWidthDp.dp,
            contentWidthFraction = 0.56f,
            contentHorizontalPadding = 56.dp,
            contentVerticalPadding = 22.dp,
            topFadeHeight = 0.dp,
            bottomFadeHeight = 190.dp,
            logoWidthFraction = 0.58f,
            backgroundMotionStrength = 1f,
        )
        maxWidthDp >= 840f -> HomeHeroLayout(
            isTablet = true,
            heroHeight = (maxWidthDp * 0.46f).dp.coerceIn(340.dp, 420.dp),
            contentMaxWidth = 560.dp,
            contentContainerMaxWidth = maxWidthDp.dp,
            contentWidthFraction = 0.62f,
            contentHorizontalPadding = 40.dp,
            contentVerticalPadding = 20.dp,
            topFadeHeight = 0.dp,
            bottomFadeHeight = 180.dp,
            logoWidthFraction = 0.56f,
            backgroundMotionStrength = 1f,
        )
        maxWidthDp >= 600f -> HomeHeroLayout(
            isTablet = true,
            heroHeight = (maxWidthDp * 0.58f).dp.coerceIn(320.dp, 380.dp),
            contentMaxWidth = 520.dp,
            contentContainerMaxWidth = maxWidthDp.dp,
            contentWidthFraction = 0.72f,
            contentHorizontalPadding = 32.dp,
            contentVerticalPadding = 18.dp,
            topFadeHeight = 0.dp,
            bottomFadeHeight = 170.dp,
            logoWidthFraction = 0.54f,
            backgroundMotionStrength = 1f,
        )
        else -> HomeHeroLayout(
            isTablet = false,
            heroHeight = mobileHeroHeight(
                maxWidthDp = maxWidthDp,
                viewportHeightDp = viewportHeightDp,
                mobileBelowSectionHeightHintDp = mobileBelowSectionHeightHintDp,
            ),
            contentMaxWidth = 480.dp,
            contentContainerMaxWidth = maxWidthDp.dp,
            contentWidthFraction = 1f,
            contentHorizontalPadding = 24.dp,
            contentVerticalPadding = 16.dp,
            topFadeHeight = 0.dp,
            bottomFadeHeight = 220.dp,
            logoWidthFraction = 0.62f,
            backgroundMotionStrength = 1f,
        )
    }
}

private fun desktopHeroHeight(
    maxWidthDp: Float,
    viewportHeightDp: Float?,
): Dp {
    val widthHeight = (maxWidthDp * 0.56f).dp.coerceIn(460.dp, 640.dp)
    val viewportHeight = viewportHeightDp ?: return widthHeight
    val baselineHeight = (viewportHeight * DESKTOP_HERO_VIEWPORT_RATIO).dp.coerceAtLeast(460.dp)
    val ultrawideProgress = ultrawideViewportProgress(
        widthDp = maxWidthDp,
        heightDp = viewportHeight,
    )
    if (ultrawideProgress <= 0f) return baselineHeight

    val ultrawideHeight = (viewportHeight * ULTRAWIDE_HERO_VIEWPORT_HEIGHT_RATIO).dp
        .coerceAtLeast(baselineHeight)
    return (
        baselineHeight.value +
            (ultrawideHeight.value - baselineHeight.value) * ultrawideProgress
        ).dp
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

private fun mobileHeroHeight(
    maxWidthDp: Float,
    viewportHeightDp: Float?,
    mobileBelowSectionHeightHintDp: Float?,
): Dp {
    val viewportDrivenHeight = viewportHeightDp?.let { (it * MOBILE_HERO_VIEWPORT_RATIO).dp }
    val widthFallbackHeight = (maxWidthDp * 1.16f).dp
    val baseHeight = if (mobileBelowSectionHeightHintDp == null) {
        viewportDrivenHeight?.coerceAtMost(widthFallbackHeight) ?: widthFallbackHeight
    } else {
        viewportDrivenHeight ?: widthFallbackHeight
    }

    val cappedHeight = if (viewportHeightDp != null && mobileBelowSectionHeightHintDp != null) {
        val maxAllowedFromViewport = (viewportHeightDp - mobileBelowSectionHeightHintDp).dp
        baseHeight.coerceAtMost(maxAllowedFromViewport)
    } else {
        baseHeight
    }

    return if (viewportHeightDp != null && mobileBelowSectionHeightHintDp != null) {
        cappedHeight.coerceIn(0.dp, MOBILE_HERO_MAX_HEIGHT_DP.dp)
    } else {
        cappedHeight.coerceIn(MOBILE_HERO_MIN_HEIGHT_DP.dp, MOBILE_HERO_MAX_HEIGHT_DP.dp)
    }
}

private fun heroBackgroundScrollTranslationY(scrollOffsetPx: Float): Float {
    return scrollOffsetPx * HERO_SCROLL_PARALLAX
}

private fun Modifier.homeHeroPagerGesture(
    pagerState: PagerState,
    itemCount: Int,
    coroutineScope: CoroutineScope,
    onDragActiveChange: (Boolean) -> Unit,
): Modifier {
    if (itemCount <= 1) return this

    return pointerInput(pagerState, itemCount) {
        awaitEachGesture {
            val down = awaitFirstDown(pass = PointerEventPass.Initial)
            val widthPx = size.width.toFloat().takeIf { it > 0f } ?: return@awaitEachGesture
            val velocityTracker = VelocityTracker().apply {
                addPosition(down.uptimeMillis, down.position)
            }
            val startPage = pagerState.currentPage
            var totalDx = 0f
            var totalDy = 0f
            var dragging = false
            var settleAnimationStarted = false

            try {
                while (true) {
                    val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    velocityTracker.addPosition(change.uptimeMillis, change.position)

                    if (!change.pressed) {
                        if (dragging) {
                            val targetPage = resolveHeroTargetPage(
                                startPage = startPage,
                                pageCount = pagerState.pageCount,
                                totalDx = totalDx,
                                velocityX = velocityTracker.calculateVelocity().x,
                                widthPx = widthPx,
                            )
                            settleAnimationStarted = true
                            coroutineScope.launch {
                                try {
                                    pagerState.slideToPage(targetPage)
                                } finally {
                                    onDragActiveChange(false)
                                }
                            }
                        }
                        break
                    }

                    val delta = change.position - change.previousPosition
                    totalDx += delta.x
                    totalDy += delta.y

                    if (!dragging) {
                        val horizontalDrag =
                            abs(totalDx) > viewConfiguration.touchSlop && abs(totalDx) > abs(totalDy)
                        val verticalDrag =
                            abs(totalDy) > viewConfiguration.touchSlop && abs(totalDy) > abs(totalDx)

                        when {
                            verticalDrag -> break
                            horizontalDrag -> {
                                dragging = true
                                onDragActiveChange(true)
                            }
                            else -> continue
                        }
                    }

                    pagerState.dispatchRawDelta(-delta.x)
                    change.consume()
                }
            } finally {
                if (dragging && !settleAnimationStarted) {
                    onDragActiveChange(false)
                }
            }
        }
    }
}

private fun resolveHeroTargetPage(
    startPage: Int,
    pageCount: Int,
    totalDx: Float,
    velocityX: Float,
    widthPx: Float,
): Int {
    val thresholdPassed = abs(totalDx) > widthPx * HERO_SWIPE_THRESHOLD_FRACTION ||
        abs(velocityX) > HERO_SWIPE_VELOCITY_THRESHOLD
    if (!thresholdPassed) return startPage

    val currentPage = startPage.coerceIn(0, pageCount - 1)
    return when {
        totalDx > 0f -> (currentPage - 1).coerceAtLeast(0)
        totalDx < 0f -> (currentPage + 1).coerceAtMost(pageCount - 1)
        else -> currentPage
    }
}
