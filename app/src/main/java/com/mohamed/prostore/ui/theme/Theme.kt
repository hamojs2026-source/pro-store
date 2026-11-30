package com.mohamed.prostore.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Luxurious dark palette: deep charcoal-navy, violet and gold accents.
val DeepBackground = Color(0xFF0B0B14)
val Violet = Color(0xFF7C5CFF)
val Gold = Color(0xFFF2C14E)
val GlassWhite = Color(0xFFFFFFFF)

private val ProStoreColors = darkColorScheme(
    primary = Violet,
    secondary = Gold,
    background = DeepBackground,
    surface = Color(0xFF16161F),
    onBackground = Color(0xFFF5F2EA),
    onSurface = Color(0xFFF5F2EA)
)

/** Full-screen gradient painted behind the glass surfaces. */
val StoreBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF17122B),
        Color(0xFF0B0B14),
        Color(0xFF101826)
    )
)

/** Translucent fill used by glass cards. */
val GlassBrush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.16f),
        Color.White.copy(alpha = 0.05f)
    )
)

val GlassBorder = Color.White.copy(alpha = 0.22f)

@Composable
fun ProStoreTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ProStoreColors,
        content = content
    )
}
