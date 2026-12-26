package com.nuvio.app.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.constrainHeight
import com.nuvio.app.features.home.components.CARD_MORPH_MS
import com.nuvio.app.features.home.components.CardMorphEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** A landscape card grows by this much both ways, so it shows the same picture as before, whole. */
internal const val LANDSCAPE_EXPAND_SCALE = 1.5f

/**
 * The height a row keeps for its grown card. It outlasts the card for a moment, so going from one
 * card to the next does not move the rows below.
 */
internal class ShelfGrowth {
    private var card by mutableStateOf<Any?>(null)
    private var restHeight by mutableStateOf(0)
    private var grownHeight by mutableStateOf(0)

    fun open(card: Any, restHeight: Int, grownHeight: Int) {
        this.card = card
        this.restHeight = restHeight
        this.grownHeight = grownHeight
    }

    fun close(card: Any) {
        if (this.card === card) this.card = null
    }

    @Composable
    fun rowModifier(): Modifier {
        val style = rememberPosterCardStyleUiState()
        val height = remember { Animatable(0f) }
        val held = card
        LaunchedEffect(held) {
            if (grownHeight == 0) return@LaunchedEffect
            val spec: AnimationSpec<Float> =
                if (style.reduceAnimations) snap() else tween(CARD_MORPH_MS, easing = CardMorphEasing)
            if (held != null) {
                if (height.value < restHeight) height.snapTo(restHeight.toFloat())
                height.animateTo(grownHeight.toFloat(), spec)
            } else {
                delay(style.hoverPreviewOpenDelayMillis + 200L)
                height.animateTo(restHeight.toFloat(), spec)
                height.snapTo(0f)
            }
        }
        return remember(height) {
            Modifier.layout { measurable, constraints ->
                val min = constraints.constrainHeight(maxOf(constraints.minHeight, height.value.roundToInt()))
                val placeable = measurable.measure(constraints.copy(minHeight = min))
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            }
        }
    }
}

internal val LocalShelfGrowth = staticCompositionLocalOf<ShelfGrowth?> { null }
