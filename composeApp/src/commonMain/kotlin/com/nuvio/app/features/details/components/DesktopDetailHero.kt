package com.nuvio.app.features.details.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.semantics.Role
import com.nuvio.app.core.ui.DesktopTopMenuHeight
import com.nuvio.app.core.ui.nuvioFocusBorder
import com.nuvio.app.core.ui.secondaryClick
import nuvio.composeapp.generated.resources.action_configure
import nuvio.composeapp.generated.resources.hero_creator
import nuvio.composeapp.generated.resources.hero_director
import nuvio.composeapp.generated.resources.hero_writer
import com.nuvio.app.core.ui.NuvioDesktopAnimation
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.build.AppFeaturePolicy
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import com.nuvio.app.core.ui.NuvioDesktopImageScaling
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.DesktopBackdropVerticalBias
import com.nuvio.app.core.ui.CinematicBackground
import com.nuvio.app.core.ui.HeroArtwork
import com.nuvio.app.core.ui.dominantBackdropBlendColor
import com.nuvio.app.core.ui.heroScrollFade
import com.nuvio.app.core.ui.heroScrollOffsetPx
import com.nuvio.app.core.ui.heroStretchZoom
import com.nuvio.app.core.ui.prepareHeroArtwork
import com.nuvio.app.core.ui.StandardDesktopViewportAspectRatio
import com.nuvio.app.core.ui.FullscreenActionButton
import com.nuvio.app.core.ui.desktopPageHorizontalPaddingForWidth
import com.nuvio.app.core.ui.fullscreenActionHorizontalInsetForWidth
import com.nuvio.app.core.ui.expandingWideArtworkWidthDp
import com.nuvio.app.core.ui.isFullscreenActionSupported
import com.nuvio.app.core.ui.WideDesktopViewportAspectRatio
import com.nuvio.app.features.details.MetaDetails
import com.nuvio.app.features.details.formatRuntimeForDisplay
import com.nuvio.app.features.tmdb.originalTmdbImageUrl
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.detail_logo_content_description
import nuvio.composeapp.generated.resources.hero_add_to_library
import nuvio.composeapp.generated.resources.hero_mark_unwatched
import nuvio.composeapp.generated.resources.playback_unavailable
import nuvio.composeapp.generated.resources.random_episode_title
import nuvio.composeapp.generated.resources.shuffle_stop
import nuvio.composeapp.generated.resources.hero_mark_watched
import nuvio.composeapp.generated.resources.hero_remove_from_library
import nuvio.composeapp.generated.resources.rating_imdb
import nuvio.composeapp.generated.resources.source_imdb
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private const val DETAIL_BACKDROP_FRACTION = 0.74f

/** Text keeps to the left third so it never runs over the artwork. */
private const val DETAIL_TEXT_WIDTH = 0.34f

@Composable
fun DesktopDetailBackdrop(
    meta: MetaDetails,
    viewportHeight: Dp,
    heroTrailerSourceUrl: String?,
    heroTrailerSourceAudioUrl: String?,
    heroTrailerReady: Boolean,
    heroTrailerPlayWhenReady: Boolean,
    heroTrailerMuted: Boolean,
    heroGradientColor: Color? = null,
    cinematic: Boolean,
    heroHeightPx: Int,
    listState: LazyListState,
    stretchPx: () -> Float,
    onBackdropLoaded: (Painter) -> Unit,
    onCinematicColor: (Color?) -> Unit,
    onHeroTrailerReady: () -> Unit,
    onHeroTrailerEnded: () -> Unit,
    onHeroTrailerError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val imageUrl = meta.background ?: meta.poster
    var image by remember(imageUrl) { mutableStateOf<coil3.Image?>(null) }
    val sideGradientColor = if (cinematic) {
        var artwork by remember(imageUrl) { mutableStateOf<HeroArtwork?>(null) }
        LaunchedEffect(image) {
            val source = image ?: return@LaunchedEffect
            artwork = prepareHeroArtwork(source, cinematic = true, background = colorScheme.background)
            onCinematicColor(artwork?.dominant)
        }
        Crossfade(artwork?.blurred, animationSpec = tween(700), label = "detail_ambient_colors") {
            CinematicBackground(it)
        }
        dominantBackdropBlendColor(artwork?.dominant ?: colorScheme.background, colorScheme.background)
    } else {
        heroGradientColor ?: colorScheme.background
    }
    val opacity = NuvioTokens.Opacity
    val trailerAlpha by animateFloatAsState(
        targetValue = if (heroTrailerReady) 1f else 0f,
        animationSpec = tween(durationMillis = NuvioTokens.Motion.sheetEnterMillis),
        label = "desktop_detail_hero_trailer_alpha",
    )
    val gradientIntensity by animateFloatAsState(
        targetValue = if (heroTrailerReady) 0.3f else 1f,
        animationSpec = tween(durationMillis = NuvioTokens.Motion.sheetEnterMillis),
        label = "desktop_detail_hero_gradient_intensity",
    )
    val heroHeight = with(LocalDensity.current) { heroHeightPx.toDp() }
    fun offsetPx() = heroScrollOffsetPx(listState, heroHeightPx.toFloat()).coerceAtMost(heroHeightPx.toFloat())
    if (cinematic) {
        // The whole banner, smaller and pushed to the end, dissolving toward the text and the lists.
        Box(
            modifier = modifier.fillMaxSize().graphicsLayer {
                translationY = -offsetPx()
                alpha = 1f - heroScrollFade(offsetPx(), heroHeightPx.toFloat())
            },
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxWidth(DETAIL_BACKDROP_FRACTION)
                    .aspectRatio(16f / 9f)
                    .heroStretchZoom(stretchPx)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.horizontalGradient(0f to Color.Transparent, 0.4f to Color.Black),
                            blendMode = BlendMode.DstIn,
                        )
                        drawRect(
                            brush = Brush.verticalGradient(0.6f to Color.Black, 1f to Color.Transparent),
                            blendMode = BlendMode.DstIn,
                        )
                    },
            ) {
                if (imageUrl != null) {
                    AsyncImage(
                        model = originalTmdbImageUrl(imageUrl),
                        contentDescription = meta.name,
                        desktopAnimation = NuvioDesktopAnimation.Always,
                        modifier = Modifier.fillMaxSize(),
                        alignment = Alignment.TopEnd,
                        contentScale = ContentScale.Crop,
                        desktopImageScaling = NuvioDesktopImageScaling.Disabled,
                        onSuccess = { state ->
                            image = state.result.image
                            onBackdropLoaded(state.painter)
                        },
                    )
                }
                if (heroTrailerSourceUrl != null) {
                    HeroTrailerPlayerSurface(
                        sourceUrl = heroTrailerSourceUrl,
                        sourceAudioUrl = heroTrailerSourceAudioUrl,
                        playWhenReady = heroTrailerPlayWhenReady,
                        muted = heroTrailerMuted,
                        fillFrame = true,
                        modifier = Modifier.fillMaxSize().graphicsLayer { alpha = trailerAlpha },
                        onReady = onHeroTrailerReady,
                        onEnded = onHeroTrailerEnded,
                        onError = onHeroTrailerError,
                    )
                }
            }
        }
        return
    }
    val frame = modifier.heroStretchZoom(stretchPx).fillMaxSize().background(sideGradientColor)
    BoxWithConstraints(modifier = frame) {
        val aspectRatio = maxWidth.value / viewportHeight.value
        val useWideArtworkFrame = aspectRatio > StandardDesktopViewportAspectRatio
        val cropSideBackdrop = aspectRatio > WideDesktopViewportAspectRatio
        val backdropWidth = if (useWideArtworkFrame) {
            expandingWideArtworkWidthDp(maxWidth.value, viewportHeight.value).dp
        } else {
            maxWidth
        }
        val backdropModifier = Modifier
            .align(Alignment.CenterEnd)
            .width(backdropWidth)
            .fillMaxHeight()
        if (imageUrl != null) {
            AsyncImage(
                model = originalTmdbImageUrl(imageUrl),
                contentDescription = meta.name,
                desktopAnimation = NuvioDesktopAnimation.Always,
                modifier = backdropModifier,
                alignment = BiasAlignment(0f, DesktopBackdropVerticalBias),
                contentScale = if (useWideArtworkFrame && !cropSideBackdrop) ContentScale.Fit else ContentScale.Crop,
                desktopImageScaling = NuvioDesktopImageScaling.Disabled,
                onSuccess = { state ->
                    image = state.result.image
                    onBackdropLoaded(state.painter)
                },
            )
        } else {
            DesktopStripePlaceholder(modifier = backdropModifier)
        }

        if (heroTrailerSourceUrl != null) {
            HeroTrailerPlayerSurface(
                sourceUrl = heroTrailerSourceUrl,
                sourceAudioUrl = heroTrailerSourceAudioUrl,
                playWhenReady = heroTrailerPlayWhenReady,
                muted = heroTrailerMuted,
                fillFrame = true,
                modifier = backdropModifier.graphicsLayer { alpha = trailerAlpha },
                onReady = onHeroTrailerReady,
                onEnded = onHeroTrailerEnded,
                onError = onHeroTrailerError,
            )
        }

        val bottomSpreadStrength = ((21f / 9f - aspectRatio) / (5f / 9f)).coerceIn(0f, 1f)
        Box(
            modifier = backdropModifier
                .drawWithCache {
                    val baseSideFade = Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.00f to sideGradientColor,
                            0.12f to sideGradientColor.copy(alpha = 0.98f * gradientIntensity),
                            0.34f to sideGradientColor.copy(alpha = opacity.overlayHeavy * gradientIntensity),
                            0.62f to sideGradientColor.copy(alpha = opacity.overlayLight * gradientIntensity),
                            0.86f to sideGradientColor.copy(alpha = opacity.subtle * gradientIntensity),
                            1.00f to Color.Transparent,
                        ),
                    )
                    val bottomSpread = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to sideGradientColor.copy(alpha = 0.12f * gradientIntensity * bottomSpreadStrength),
                            0.55f to sideGradientColor.copy(alpha = 0.12f * gradientIntensity * bottomSpreadStrength),
                            1.00f to Color.Transparent,
                        ),
                        center = Offset(0f, size.height * 1.15f),
                        radius = size.width * 0.72f,
                    )
                    onDrawBehind {
                        drawRect(baseSideFade)
                        if (bottomSpreadStrength > 0f) drawRect(bottomSpread)
                    }
                },
        )
    }
}

@Composable
fun DesktopDetailHero(
    meta: MetaDetails,
    showOverallRatings: Boolean,
    isMdbListActive: Boolean,
    ratingOrder: List<String>,
    playButtonLabel: String,
    isPrimaryPlayEnabled: Boolean,
    isSaved: Boolean,
    isWatched: Boolean,
    onHeightChanged: (Int) -> Unit,
    heroTrailerSourceUrl: String?,
    heroTrailerReady: Boolean,
    heroTrailerMuted: Boolean,
    onHeroTrailerMuteToggle: () -> Unit,
    onPlayClick: () -> Unit,
    onPlayLongClick: (() -> Unit)?,
    onShuffleClick: (() -> Unit)?,
    shuffleEnabled: Boolean,
    onWatchedClick: () -> Unit,
    onSaveClick: () -> Unit,
    onSaveLongClick: (() -> Unit)?,
    stretchPx: () -> Float = { 0f },
) {
    val colorScheme = MaterialTheme.colorScheme
    val space = NuvioTokens.Space
    val trailerAlpha by animateFloatAsState(
        targetValue = if (heroTrailerReady) 1f else 0f,
        animationSpec = tween(durationMillis = NuvioTokens.Motion.sheetEnterMillis),
        label = "desktop_detail_hero_controls_alpha",
    )
    var logoLoadError by remember(meta.id, meta.logo) { mutableStateOf(false) }
    val logoUrl = meta.logo?.takeIf { it.isNotBlank() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val stretch = stretchPx().coerceAtLeast(0f).roundToInt()
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height + stretch) { placeable.place(0, stretch) }
            }
            .heightIn(min = 660.dp)
            .onSizeChanged { onHeightChanged(it.height) },
    ) {
        val actionHorizontalInset = fullscreenActionHorizontalInsetForWidth(maxWidth.value)
        val pageHorizontalPadding = desktopPageHorizontalPaddingForWidth(maxWidth.value)

        val textWidth = (maxWidth * DETAIL_TEXT_WIDTH).coerceIn(360.dp, 620.dp)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(
                    start = pageHorizontalPadding,
                    end = space.s32,
                    bottom = space.s32,
                ),
        ) {
            if (logoUrl != null && !logoLoadError) {
                AsyncImage(
                    model = logoUrl,
                    contentDescription = stringResource(Res.string.detail_logo_content_description, meta.name),
                    modifier = Modifier
                        .widthIn(max = textWidth)
                        .height(120.dp),
                    alignment = Alignment.CenterStart,
                    contentScale = ContentScale.Fit,
                    onError = { logoLoadError = true },
                )
            } else {
                Text(
                    text = meta.name,
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onBackground,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = textWidth * 1.4f),
                )
            }
            Spacer(modifier = Modifier.height(space.s20))
            Row(
                horizontalArrangement = Arrangement.spacedBy(space.s12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // With nothing able to play the title, the button leads to the setup instead.
                val configureSources = LocalConfigureSources.current.takeIf { !isPrimaryPlayEnabled }
                DetailPlayPill(
                    label = when {
                        isPrimaryPlayEnabled -> playButtonLabel
                        configureSources != null -> stringResource(Res.string.action_configure)
                        else -> stringResource(Res.string.playback_unavailable)
                    },
                    configures = configureSources != null,
                    enabled = isPrimaryPlayEnabled || configureSources != null,
                    onClick = configureSources ?: onPlayClick,
                    onLongClick = onPlayLongClick.takeIf { isPrimaryPlayEnabled },
                )
                DetailIconAction(
                    label = stringResource(
                        if (isSaved) Res.string.hero_remove_from_library else Res.string.hero_add_to_library,
                    ),
                    icon = if (isSaved) Icons.Default.Bookmark else Icons.Default.Add,
                    active = false,
                    progress = 1f,
                    size = DetailHeroButtonSize,
                    onClick = onSaveClick,
                    onLongClick = onSaveLongClick,
                )
                DetailIconAction(
                    label = stringResource(
                        if (isWatched) Res.string.hero_mark_unwatched else Res.string.hero_mark_watched,
                    ),
                    icon = if (isWatched) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    active = isWatched,
                    progress = 1f,
                    size = DetailHeroButtonSize,
                    onClick = onWatchedClick,
                )
                onShuffleClick?.let {
                    DetailIconAction(
                        label = stringResource(
                            if (shuffleEnabled) Res.string.shuffle_stop else Res.string.random_episode_title,
                        ),
                        icon = if (shuffleEnabled) Icons.Default.Stop else Icons.Default.Shuffle,
                        active = shuffleEnabled,
                        progress = 1f,
                        size = DetailHeroButtonSize,
                        onClick = it,
                    )
                }
            }
            Spacer(modifier = Modifier.height(space.s16))
            val isSeries = meta.type.equals("series", true) || meta.type.equals("tv", true)
            val directors = meta.director.joinToString(", ")
            val writers = meta.writer.joinToString(", ")
            val credit = when {
                directors.isNotBlank() -> stringResource(
                    if (isSeries) Res.string.hero_creator else Res.string.hero_director,
                    directors,
                )
                writers.isNotBlank() -> stringResource(Res.string.hero_writer, writers)
                else -> null
            }
            credit?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = textWidth),
                )
                Spacer(modifier = Modifier.height(space.s12))
            }
            if (isMdbListActive && meta.externalRatings.isNotEmpty()) {
                DetailRatingsRow(
                    ratings = meta.externalRatings,
                    ratingOrder = ratingOrder,
                    modifier = Modifier.widthIn(max = 520.dp),
                )
                Spacer(modifier = Modifier.height(space.s12))
            }
            meta.description?.takeIf { it.isNotBlank() }?.let { synopsis ->
                ExpandableDescription(
                    text = synopsis,
                    collapsedMaxLines = 4,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = colorScheme.onSurface,
                    modifier = Modifier.widthIn(max = textWidth),
                )
                Spacer(modifier = Modifier.height(space.s12))
            }
            if (meta.genres.isNotEmpty()) {
                Text(
                    text = meta.genres.take(6).joinToString(" \u2022 "),
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = textWidth),
                )
                Spacer(modifier = Modifier.height(space.s8))
            }
            DesktopHeroMetaRow(meta = meta, showOverallRatings = showOverallRatings && !isMdbListActive)
        }

        if (heroTrailerSourceUrl != null) {
            Surface(
                onClick = onHeroTrailerMuteToggle,
                enabled = heroTrailerReady,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(
                        top = DesktopTopMenuHeight + space.s8,
                        end = actionHorizontalInset + if (isFullscreenActionSupported) 60.dp else 0.dp,
                    )
                    .size(48.dp)
                    .graphicsLayer { alpha = trailerAlpha },
                shape = CircleShape,
                color = colorScheme.surfaceVariant.copy(alpha = 0.82f),
                contentColor = colorScheme.onSurface,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (heroTrailerMuted) {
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

        if (isFullscreenActionSupported) {
            FullscreenActionButton(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset { IntOffset(0, -stretchPx().coerceAtLeast(0f).roundToInt()) }
                    .statusBarsPadding()
                    .padding(top = DesktopTopMenuHeight + space.s8, end = actionHorizontalInset),
                buttonSize = 48.dp,
                iconSize = 24.dp,
                containerColor = colorScheme.surfaceVariant.copy(alpha = 0.82f),
                contentColor = colorScheme.onSurface,
            )
        }
    }
}

private val DetailHeroButtonSize = 48.dp

/** White whether focused or not, and as tall as the round buttons beside it. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DetailPlayPill(
    label: String,
    configures: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .height(DetailHeroButtonSize)
            .nuvioFocusBorder(CircleShape)
            .clip(CircleShape)
            .background(if (enabled) Color.White else Color.White.copy(alpha = 0.22f))
            .combinedClickable(enabled = enabled, onClick = onClick, onLongClick = onLongClick, role = Role.Button)
            .secondaryClick(onLongClick)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val tint = if (enabled) Color.Black else Color.White.copy(alpha = 0.6f)
        Icon(
            imageVector = if (configures) Icons.Default.Settings else Icons.Default.PlayArrow,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(if (configures) 20.dp else 24.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tint,
            maxLines = 1,
        )
    }
}

@Composable
private fun DesktopHeroMetaRow(meta: MetaDetails, showOverallRatings: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    val space = NuvioTokens.Space
    val opacity = NuvioTokens.Opacity
    val metaItems = buildList {
        desktopYearLabel(meta)?.let(::add)
        desktopSeasonCountLabel(meta)?.let(::add)
        formatRuntimeForDisplay(meta.runtime)?.let(::add)
    }
    val validImdbRating = meta.imdbRating
        ?.takeIf { raw -> raw.toDoubleOrNull()?.let { it > 0.0 } == true }
    val ratingMedia = remember(meta) { meta.ratingReference() }
    val ratingState by rememberRatingState(ratingMedia)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space.s16),
    ) {
        metaItems.forEach { item ->
            Text(
                text = item,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = NuvioTokens.Type.bodyLg,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = NuvioTokens.LetterSpacing.none,
                ),
                color = colorScheme.onBackground,
                maxLines = 1,
            )
        }
        meta.ageRating?.takeIf { it.isNotBlank() }?.let { rating ->
            Box(
                modifier = Modifier
                    .border(
                        NuvioTokens.Border.thin,
                        colorScheme.onBackground.copy(alpha = opacity.overlayLight),
                        RoundedCornerShape(NuvioTokens.Radius.sm),
                    )
                    .padding(horizontal = space.s8, vertical = space.s2),
            ) {
                Text(
                    text = rating,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = NuvioTokens.Type.bodySm,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = NuvioTokens.LetterSpacing.none,
                    ),
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }
        if (validImdbRating != null && showOverallRatings) {
            val imdbTextStyle = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ImdbRatingSourceLabel(
                    storeTextStyle = imdbTextStyle,
                    storeTextColor = ImdbYellow,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = validImdbRating,
                    style = imdbTextStyle,
                    color = ImdbYellow,
                )
            }
        }
        if (ratingState.isAvailable) {
            DetailRating(
                media = ratingMedia,
                title = meta.name,
                state = ratingState,
            )
        }
    }
}
