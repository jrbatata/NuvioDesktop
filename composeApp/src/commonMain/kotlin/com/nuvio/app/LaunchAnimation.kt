package com.nuvio.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nuvio.app.features.settings.AppIconOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.app_brand_name
import nuvio.composeapp.generated.resources.launch_symbol
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal val LocalLaunchAnimationLoading = staticCompositionLocalOf<((Boolean) -> Unit)?> { null }

internal val LocalLaunchIcon = staticCompositionLocalOf { AppIconOption.ORIGINAL }

/** The symbol settles into place and holds for a moment. */
@Composable
internal fun LaunchAnimation(onFinished: () -> Unit) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    val progress = remember { Animatable(0f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        val visibleState = if (isDesktop) Lifecycle.State.STARTED else Lifecycle.State.RESUMED
        lifecycle.currentStateFlow.first { it.isAtLeast(visibleState) }
        withFrameNanos { }
        progress.animateTo(1f, tween(600, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)))
        delay(350)
        currentOnFinished()
    }

    Image(
        painter = painterResource(Res.drawable.launch_symbol),
        contentDescription = stringResource(Res.string.app_brand_name),
        modifier = Modifier
            .size(180.dp)
            .graphicsLayer {
                alpha = progress.value
                val scale = 0.92f + 0.08f * progress.value
                scaleX = scale
                scaleY = scale
            },
    )
}
