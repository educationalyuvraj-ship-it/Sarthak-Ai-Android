package com.satarkai.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidianBg = Color(0xFF090D16)
val ObsidianSurface = Color(0xFF111827)
val ObsidianCard = Color(0xFF161F31)
val IndigoAccent = Color(0xFF6366F1)
val CyanAccent = Color(0xFF0EA5E9)
val SafeGreen = Color(0xFF10B981)
val CautionAmber = Color(0xFFF59E0B)
val DangerRed = Color(0xFFEF4444)

val AlabasterBg = Color(0xFFF8FAFC)
val AlabasterSurface = Color(0xFFFFFFFF)
val AlabasterCard = Color(0xFFF1F5F9)

private val ObsidianColorScheme = darkColorScheme(
    primary = IndigoAccent,
    onPrimary = Color.White,
    secondary = CyanAccent,
    background = ObsidianBg,
    onBackground = Color(0xFFF1F5F9),
    surface = ObsidianSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = Color(0xFF94A3B8),
    error = DangerRed
)

private val AlabasterColorScheme = lightColorScheme(
    primary = IndigoAccent,
    onPrimary = Color.White,
    secondary = CyanAccent,
    background = AlabasterBg,
    onBackground = Color(0xFF0F172A),
    surface = AlabasterSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = AlabasterCard,
    onSurfaceVariant = Color(0xFF475569),
    error = DangerRed
)

@Composable
fun SatarkTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) ObsidianColorScheme else AlabasterColorScheme,
        content = content
    )
}
