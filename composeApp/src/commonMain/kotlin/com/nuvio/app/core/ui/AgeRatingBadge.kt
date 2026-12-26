package com.nuvio.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Brazilian content rating colours. Ratings from other systems get a neutral box. */
private fun ageRatingColors(rating: String): Pair<Color, Color>? = when (rating.trim().removeSuffix("+")) {
    "L" -> Color(0xFF0C9447) to Color.White
    "10" -> Color(0xFF0F7DC2) to Color.White
    "12" -> Color(0xFFF8C411) to Color.Black
    "14" -> Color(0xFFE67824) to Color.White
    "16" -> Color(0xFFDB2827) to Color.White
    "18" -> Color(0xFF1D1815) to Color.White
    else -> null
}

@Composable
internal fun AgeRatingBadge(rating: String, modifier: Modifier = Modifier) {
    val colors = ageRatingColors(rating)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(colors?.first ?: Color(0xFF45454A))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (colors != null) rating.trim().removeSuffix("+") else rating.trim(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = colors?.second ?: Color.White,
            maxLines = 1,
        )
    }
}
