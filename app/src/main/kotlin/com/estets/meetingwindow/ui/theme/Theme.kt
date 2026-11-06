package com.estets.meetingwindow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Palette matching the iPhone app: deep navy, amber accent, mint for "fits". */
object Palette {
    val Navy = Color(0xFF0B1220)
    val Card = Color(0xFF151D30)
    val Control = Color(0xFF1F2A44)
    val Amber = Color(0xFFF2A93B)
    val OnAmber = Color(0xFF1A1200)
    val Mint = Color(0xFF4CD964)
    val Coral = Color(0xFFFF7A59)
    val ChipLight = Color(0xFFE4E9F4)
    val ChipDark = Color(0xFF2E3B5E)
    val TextPrimary = Color(0xFFF5F7FB)
    val TextSecondary = Color(0xFF9AA4BD)
    val Outline = Color(0xFF34405E)
}

private val Scheme = darkColorScheme(
    primary = Palette.Amber,
    onPrimary = Palette.OnAmber,
    secondary = Palette.Mint,
    onSecondary = Palette.Navy,
    background = Palette.Navy,
    onBackground = Palette.TextPrimary,
    surface = Palette.Card,
    onSurface = Palette.TextPrimary,
    surfaceVariant = Palette.Control,
    onSurfaceVariant = Palette.TextSecondary,
    outline = Palette.Outline,
    error = Palette.Coral,
)

@Composable
fun MeetingWindowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Scheme,
        typography = Typography(),
        content = content,
    )
}
