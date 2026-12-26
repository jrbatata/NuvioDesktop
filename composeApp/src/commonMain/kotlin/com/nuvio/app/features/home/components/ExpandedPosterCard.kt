package com.nuvio.app.features.home.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.controller.ControllerFocusEngine
import com.nuvio.app.controller.LocalControllerGroupKey
import com.nuvio.app.controller.rememberIsControllerNavigationActive
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.core.ui.AgeRatingBadge
import com.nuvio.app.core.ui.ArtworkTextArea
import com.nuvio.app.core.ui.BlurredArtwork
import com.nuvio.app.core.ui.NuvioAsyncImage
import com.nuvio.app.features.details.MetaDetails
import com.nuvio.app.features.details.MetaDetailsRepository
import com.nuvio.app.features.details.formatRuntimeForDisplay
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.stableKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** True inside a horizontal shelf, where a poster has room to widen in place. */
internal val LocalPosterExpandsInRow = staticCompositionLocalOf { false }

internal val CardMorphEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
internal const val CARD_MORPH_MS = 420

/** Expanded once the pointer or the keyboard has rested on the card for [dwellMillis]. */
@Composable
internal fun rememberPosterExpanded(
    item: MetaPreview,
    enabled: Boolean,
    dwellMillis: Int,
    focusId: String,
    hoverSource: MutableInteractionSource,
): State<Boolean> {
    val hovered by hoverSource.collectIsHoveredAsState()
    val navigating = rememberIsControllerNavigationActive()
    val groupKey = LocalControllerGroupKey.current
    val focused = produceState(false, focusId, groupKey, navigating) {
        val nodeId = if (groupKey.isNullOrEmpty()) focusId else "$focusId@$groupKey"
        if (!navigating) {
            value = false
        } else {
            ControllerFocusEngine.focusedNodeId.map { it == nodeId }.distinctUntilChanged().collect { value = it }
        }
    }
    val active = enabled && (if (navigating) focused.value else hovered)
    val expanded = remember(item.stableKey()) { mutableStateOf(false) }
    LaunchedEffect(active, item.stableKey()) {
        if (active) delay(dwellMillis.toLong())
        expanded.value = active
    }
    return expanded
}

/** Details of cards that were opened, kept so a card that opens again has its facts at once. */
private object ExpandedCardDetails {
    private val entries = LinkedHashMap<String, MetaDetails>()

    fun cached(item: MetaPreview): MetaDetails? = entries[item.stableKey()]

    suspend fun load(item: MetaPreview): MetaDetails? {
        cached(item)?.let { return it }
        val details = try {
            MetaDetailsRepository.fetch(type = item.type, id = item.id)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Throwable) {
            null
        } ?: return null
        entries[item.stableKey()] = details
        if (entries.size > 60) entries.remove(entries.keys.first())
        return details
    }
}

/**
 * What a card shows once it has grown: its landscape art and, over a blurred and darkened foot of
 * that art, the title and facts.
 */
@Composable
internal fun BoxScope.ExpandedPosterContent(item: MetaPreview, cardHeight: Dp, landscapeArt: Boolean) {
    val details by produceState(ExpandedCardDetails.cached(item), item.stableKey()) {
        value = ExpandedCardDetails.load(item)
    }
    val artUrl = item.banner ?: details?.background ?: item.poster

    // Arrives once the card is most of the way open, so text never reflows while it widens.
    val appear = remember(item.stableKey()) { Animatable(0f) }
    val reduceAnimations = rememberPosterCardStyleUiState().reduceAnimations
    LaunchedEffect(item.stableKey()) {
        appear.animateTo(
            1f,
            if (reduceAnimations) tween(150) else tween(280, delayMillis = 180, easing = CardMorphEasing),
        )
    }

    if (!landscapeArt) {
        NuvioAsyncImage(
            model = artUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
    }
    Box(Modifier.matchParentSize().graphicsLayer { alpha = appear.value }) {
        BlurredArtwork(
            url = artUrl,
            area = ArtworkTextArea.CARD_BOTTOM,
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .graphicsLayer { translationY = (1f - appear.value) * 10.dp.toPx() }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            val ageRating = (details?.ageRating ?: item.ageRating)?.trim()?.takeIf { it.isNotEmpty() }
            val year = item.releaseInfo?.take(4)?.takeIf { it.length == 4 && it.all(Char::isDigit) }
            val runtime = formatRuntimeForDisplay(details?.runtime ?: item.runtime)?.takeIf { it.isNotBlank() }
            val genres = (details?.genres?.takeIf { it.isNotEmpty() } ?: item.genres).take(2)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ageRating?.let { AgeRatingBadge(it) }
                Text(
                    text = (listOfNotNull(year, runtime) + genres).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            val description = (details?.description ?: item.description)?.takeIf { it.isNotBlank() }
            // Over a landscape card a synopsis would cover the faces.
            if (!landscapeArt && cardHeight >= 170.dp && description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
