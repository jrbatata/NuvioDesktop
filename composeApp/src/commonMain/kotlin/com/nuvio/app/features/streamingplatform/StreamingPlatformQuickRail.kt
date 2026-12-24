package com.nuvio.app.features.streamingplatform

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nuvio.app.controller.ControllerFocusZone
import com.nuvio.app.controller.controllerFocusable
import com.nuvio.app.core.ui.nuvioDesktopDragScroll
import androidx.compose.foundation.gestures.Orientation

@Composable
fun StreamingPlatformQuickRail(
    onPlatformSelected: (StreamingPlatformDefinition) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    platforms: List<StreamingPlatformDefinition> = StreamingPlatformCatalog,
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = modifier
            .horizontalScroll(scrollState)
            .nuvioDesktopDragScroll(scrollState, Orientation.Horizontal)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        platforms.forEach { platform ->
            StreamingPlatformChip(
                platform = platform,
                onClick = { onPlatformSelected(platform) },
            )
        }
    }
}

@Composable
private fun StreamingPlatformChip(
    platform: StreamingPlatformDefinition,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = platform.brandColor.copy(alpha = 0.92f),
        modifier = Modifier.controllerFocusable(
            id = "platform_chip_${platform.id.routeSlug}",
            zone = ControllerFocusZone.Navigation,
            shape = RoundedCornerShape(50),
            cornerRadius = 50.dp,
            selectLabel = platform.displayName,
            onSelect = onClick,
        ),
    ) {
        Text(
            text = platform.displayName,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            maxLines = 1,
        )
    }
}