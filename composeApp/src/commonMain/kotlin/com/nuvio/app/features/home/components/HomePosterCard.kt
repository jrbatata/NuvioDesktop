package com.nuvio.app.features.home.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.nuvio.app.core.ui.PosterZoomOverlayCoordinator
import com.nuvio.app.features.home.stableKey
import kotlinx.coroutines.delay
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.nuvio.app.core.format.formatReleaseDateForDisplay
import com.nuvio.app.core.ui.NuvioPosterCard
import com.nuvio.app.core.ui.NuvioPosterShape
import com.nuvio.app.core.ui.desktopCatalogShelfPosterBaseWidthDp
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.library.LocalLibraryMembershipLookup
import com.nuvio.app.features.home.PosterShape
import com.nuvio.app.isDesktop

@Composable
fun HomePosterCard(
    item: MetaPreview,
    modifier: Modifier = Modifier,
    useLandscapeBackdropMode: Boolean = false,
    isWatched: Boolean = false,
    isInLibrary: Boolean? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    showLandscapeOverlay: Boolean = true,
) {
    val posterCardStyle = rememberPosterCardStyleUiState()
    val isLandscapeMode = useLandscapeBackdropMode || posterCardStyle.catalogLandscapeModeEnabled
    val effectiveLandscapePoster = if (posterCardStyle.alwaysShowLandscapeClearlogo) null else item.landscapePoster
    val imageUrl = if (isLandscapeMode) {
        effectiveLandscapePoster ?: item.banner ?: item.poster
    } else item.poster
    val fallbackImageUrl = if (isLandscapeMode && !effectiveLandscapePoster.isNullOrBlank()) {
        // Landscape custom poster -> fall back to original backdrop, then portrait
        item.banner ?: item.rawPosterUrl
    } else {
        item.rawPosterUrl
    }
    val detailLine = if (isLandscapeMode || posterCardStyle.hideLabelsEnabled) {
        null
    } else {
        androidx.compose.runtime.remember(item.releaseInfo) {
            item.releaseInfo?.let { formatReleaseDateForDisplay(it) }
        }
    }

    val sharedHoverSource = if (isDesktop && posterCardStyle.hoverPreviewEnabled) {
        remember { MutableInteractionSource() }
    } else {
        null
    }

    val inLibrary = isInLibrary ?: LocalLibraryMembershipLookup.current.contains(item.id, item.type)
    if (sharedHoverSource != null && LocalPosterExpandsInRow.current) {
        val focusId = remember(item.stableKey()) { "poster_${item.stableKey().hashCode()}" }
        val expanded by rememberPosterExpanded(
            item = item,
            enabled = !PosterZoomOverlayCoordinator.isVisible,
            dwellMillis = posterCardStyle.hoverPreviewOpenDelayMillis,
            focusId = focusId,
            hoverSource = sharedHoverSource,
        )
        val bringIntoView = remember { BringIntoViewRequester() }
        LaunchedEffect(expanded) {
            if (!expanded) return@LaunchedEffect
            delay(CARD_MORPH_MS.toLong())
            bringIntoView.bringIntoView()
        }
        NuvioPosterCard(
            title = item.name,
            imageUrl = imageUrl,
            modifier = modifier.bringIntoViewRequester(bringIntoView).hoverable(sharedHoverSource),
            fallbackImageUrl = fallbackImageUrl,
            basePosterWidthDp = desktopCatalogShelfPosterBaseWidthDp(posterCardStyle.widthDp),
            shape = if (isLandscapeMode) NuvioPosterShape.Landscape else item.posterShape.toNuvioPosterShape(),
            detailLine = detailLine,
            showTitleBelow = !posterCardStyle.hideLabelsEnabled,
            bottomLeftText = item.name.takeIf { isLandscapeMode && showLandscapeOverlay && effectiveLandscapePoster.isNullOrBlank() },
            isWatched = isWatched,
            isInLibrary = inLibrary,
            onClick = onClick,
            onLongClick = onLongClick,
            hoverInteractionSource = sharedHoverSource,
            focusId = focusId,
            expanded = expanded,
            expandedContent = { cardHeight ->
                ExpandedPosterContent(item = item, cardHeight = cardHeight, landscapeArt = isLandscapeMode)
            },
        )
        return
    }

    HomePosterHoverPreview(
        item = item,
        isWatched = isWatched,
        onClick = onClick,
        onLongClick = onLongClick,
        anchorInteractionSource = sharedHoverSource,
    ) { hoverModifier ->
        NuvioPosterCard(
            title = item.name,
            imageUrl = imageUrl,
            modifier = modifier.then(hoverModifier),
            fallbackImageUrl = fallbackImageUrl,
            basePosterWidthDp = desktopCatalogShelfPosterBaseWidthDp(posterCardStyle.widthDp),
            shape = if (isLandscapeMode) NuvioPosterShape.Landscape else item.posterShape.toNuvioPosterShape(),
            detailLine = detailLine,
            showTitleBelow = !posterCardStyle.hideLabelsEnabled,
            bottomLeftText = item.name.takeIf { isLandscapeMode && showLandscapeOverlay && effectiveLandscapePoster.isNullOrBlank() },
            isWatched = isWatched,
            isInLibrary = inLibrary,
            onClick = onClick,
            onLongClick = onLongClick,
            hoverInteractionSource = sharedHoverSource,
        )
    }
}

private fun PosterShape.toNuvioPosterShape(): NuvioPosterShape =
    when (this) {
        PosterShape.Poster -> NuvioPosterShape.Poster
        PosterShape.Square -> NuvioPosterShape.Square
        PosterShape.Landscape -> NuvioPosterShape.Landscape
    }
