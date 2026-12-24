package com.nuvio.app.features.streams

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nuvio.app.features.home.MetaPreview

@Composable
internal fun StreamAvailabilityPosterOverlay(
    item: MetaPreview,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!enabled) return
    val availability = rememberPlaybackAvailability()
    val canStream = remember(item.id, item.type, availability) {
        availability.canStream(item.type, item.id)
    }
    if (!canStream) return
    Box(
        modifier = modifier
            .padding(6.dp)
            .size(22.dp)
            .background(Color(0xFF1DB954).copy(alpha = 0.92f), CircleShape),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(14.dp),
        )
    }
}