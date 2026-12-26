package com.nuvio.app.features.streamingplatform

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.hub_apple_tv
import nuvio.composeapp.generated.resources.hub_disney_plus
import nuvio.composeapp.generated.resources.hub_hbo_max
import nuvio.composeapp.generated.resources.hub_netflix
import nuvio.composeapp.generated.resources.hub_prime_video
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

internal val StreamingPlatformId.logo: DrawableResource
    get() = when (this) {
        StreamingPlatformId.DisneyPlus -> Res.drawable.hub_disney_plus
        StreamingPlatformId.HboMax -> Res.drawable.hub_hbo_max
        StreamingPlatformId.Netflix -> Res.drawable.hub_netflix
        StreamingPlatformId.PrimeVideo -> Res.drawable.hub_prime_video
        StreamingPlatformId.AppleTv -> Res.drawable.hub_apple_tv
    }

/**
 * Size that gives each wordmark the same visual weight. A shared box does not: wide marks
 * would look small next to square ones.
 */
internal val StreamingPlatformId.logoSize: DpSize
    get() = when (this) {
        StreamingPlatformId.Netflix -> DpSize(44.dp, 12.dp)
        StreamingPlatformId.DisneyPlus -> DpSize(40.dp, 22.dp)
        StreamingPlatformId.HboMax -> DpSize(29.dp, 21.dp)
        StreamingPlatformId.PrimeVideo -> DpSize(52.dp, 16.dp)
        StreamingPlatformId.AppleTv -> DpSize(36.dp, 17.dp)
    }

@Composable
fun StreamingPlatformLogo(
    platform: StreamingPlatformDefinition,
    modifier: Modifier = Modifier,
    height: Dp = 22.dp,
    maxWidth: Dp = 88.dp,
) {
    Image(
        painter = painterResource(platform.id.logo),
        contentDescription = platform.displayName,
        modifier = modifier
            .height(height)
            .widthIn(max = maxWidth),
        contentScale = ContentScale.Fit,
        colorFilter = ColorFilter.tint(Color.White),
    )
}
