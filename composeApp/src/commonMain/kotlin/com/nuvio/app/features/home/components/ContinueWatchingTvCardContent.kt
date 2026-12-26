package com.nuvio.app.features.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.nuvio.app.core.ui.ArtworkTextArea
import com.nuvio.app.core.ui.BlurredArtwork

/**
 * What sits on a Continue Watching card in the TV app style: the title's name over the art and,
 * along a blurred bottom edge, play, a short progress bar, the episode and time left, and a
 * hint that holding select opens the options.
 */
@Composable
internal fun BoxScope.ContinueWatchingTvOverlay(
    artworkUrl: String?,
    title: String,
    caption: String,
    progressFraction: Float?
) {
    BlurredArtwork(
        url = artworkUrl,
        area = ArtworkTextArea.CARD_BOTTOM,
        modifier = Modifier.fillMaxSize()
    )

    // Sits right above the bottom row, which is 32 dp tall.
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = Color.White,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .align(Alignment.BottomStart)
            .fillMaxWidth(0.85f)
            .padding(start = 12.dp, bottom = 34.dp)
    )

    val faded = Color.White.copy(alpha = 0.82f)
    Row(
        modifier = Modifier
            .align(Alignment.BottomStart)
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = faded, modifier = Modifier.size(14.dp))
        if (progressFraction != null) {
            Box(
                Modifier
                    .width(30.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.35f))
            ) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        // A sliver of progress still has to read as a dot.
                        .fillMaxWidth(progressFraction.coerceIn(0.14f, 1f))
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
        Text(
            text = caption,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = faded,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.Default.MoreHoriz, contentDescription = null, tint = faded, modifier = Modifier.size(16.dp))
    }
}
