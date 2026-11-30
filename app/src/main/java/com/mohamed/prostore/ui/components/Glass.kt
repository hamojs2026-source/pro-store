package com.mohamed.prostore.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mohamed.prostore.data.AppItem
import com.mohamed.prostore.data.SampleData
import com.mohamed.prostore.ui.theme.GlassBorder
import com.mohamed.prostore.ui.theme.GlassBrush
import com.mohamed.prostore.ui.theme.Gold

/** A frosted-glass style card: translucent fill, soft border, big corners. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Int = 24,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner.dp))
            .background(GlassBrush)
            .border(1.dp, GlassBorder, RoundedCornerShape(corner.dp))
            .padding(16.dp)
    ) { content() }
}

private val iconGradients = listOf(
    listOf(Color(0xFF7C5CFF), Color(0xFF3FA7FF)),
    listOf(Color(0xFFF2C14E), Color(0xFFFF7A59)),
    listOf(Color(0xFF2ED3A6), Color(0xFF1B7F79)),
    listOf(Color(0xFFFF5C8A), Color(0xFF7C5CFF))
)

/**
 * App icon: loads iconUrl with Coil when present, otherwise renders a
 * gradient tile with the app's first letter (no broken images, ever).
 */
@Composable
fun AppIcon(app: AppItem, size: Int = 56) {
    val shape = RoundedCornerShape((size / 4).dp)
    if (app.iconUrl.isNotBlank()) {
        AsyncImage(
            model = app.iconUrl,
            contentDescription = app.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size.dp).clip(shape)
        )
    } else {
        val gradient = iconGradients[(app.name.hashCode() and Int.MAX_VALUE) % iconGradients.size]
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(shape)
                .background(Brush.linearGradient(gradient)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = app.name.trim().firstOrNull()?.toString() ?: "P",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size / 2.4).sp
            )
        }
    }
}

/** Read-only or interactive 5-star row. */
@Composable
fun RatingStars(
    rating: Double,
    modifier: Modifier = Modifier,
    starSize: Int = 16,
    onRate: ((Int) -> Unit)? = null
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            val filled = rating >= i - 0.25
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "$i",
                tint = if (filled) Gold else Color.White.copy(alpha = 0.30f),
                modifier = Modifier
                    .size(starSize.dp)
                    .then(if (onRate != null) Modifier.clickable { onRate(i) } else Modifier)
            )
        }
    }
}

/** Compact list row used in charts / search results. */
@Composable
fun AppRow(app: AppItem, rank: Int? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (rank != null) {
            Text(
                text = rank.toString(),
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.65f),
                modifier = Modifier.width(26.dp)
            )
        }
        AppIcon(app, size = 52)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                app.name,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                SampleData.categoryName(app.category) + " • " + app.developer,
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                RatingStars(app.rating, starSize = 13)
                Spacer(Modifier.width(6.dp))
                Text(
                    String.format("%.1f", app.rating),
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }
        }
    }
}

/** Formats 150 -> "150", 12_400 -> "12K+" like the big stores do. */
fun formatDownloads(count: Int): String = when {
    count >= 1_000_000 -> String.format("%.1fM+", count / 1_000_000.0)
    count >= 1_000 -> String.format("%.0fK+", count / 1_000.0)
    else -> count.toString()
}
