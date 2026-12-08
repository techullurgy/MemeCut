package com.techullurgy.memecut.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** MemeCut brand yellow. */
val BrandYellow = Color(0xFFFEE440)

/** Brand ink (the dark of the app icon); used on top of the brand yellow (contrast ratio > 15:1). */
val BrandInk = Color(0xFF111111)

private val OnBrand = BrandInk

internal val DarkColorScheme = darkColorScheme(
    primary = BrandYellow,
    onPrimary = OnBrand,
    primaryContainer = Color(0xFF3D3500),
    onPrimaryContainer = Color(0xFFFFF1A0),
    secondary = Color(0xFFD9CC7A),
    onSecondary = Color(0xFF2E2800),
    secondaryContainer = Color(0xFF2A2716),
    onSecondaryContainer = Color(0xFFEFE49A),
    tertiary = Color(0xFF8FE3D0),
    onTertiary = Color(0xFF00382F),
    background = Color(0xFF0D0D0F),
    onBackground = Color(0xFFF2F0E8),
    surface = Color(0xFF0D0D0F),
    onSurface = Color(0xFFF2F0E8),
    surfaceVariant = Color(0xFF26251F),
    onSurfaceVariant = Color(0xFFC9C6B6),
    surfaceContainerLowest = Color(0xFF08080A),
    surfaceContainerLow = Color(0xFF141416),
    surfaceContainer = Color(0xFF1A1A1D),
    surfaceContainerHigh = Color(0xFF232326),
    surfaceContainerHighest = Color(0xFF2D2D31),
    outline = Color(0xFF8D8A7C),
    outlineVariant = Color(0xFF38372F),
    error = Color(0xFFFF6B5E),
    onError = Color(0xFF3A0500),
    errorContainer = Color(0xFF5C1A12),
    onErrorContainer = Color(0xFFFFDAD5),
)

internal val LightColorScheme = lightColorScheme(
    primary = BrandYellow,
    onPrimary = OnBrand,
    primaryContainer = Color(0xFFFFF4A8),
    onPrimaryContainer = Color(0xFF3A3000),
    secondary = Color(0xFF6B5E00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3EBBE),
    onSecondaryContainer = Color(0xFF2B2500),
    tertiary = Color(0xFF006B5A),
    onTertiary = Color.White,
    background = Color(0xFFFBFAF4),
    onBackground = Color(0xFF1B1B16),
    surface = Color(0xFFFBFAF4),
    onSurface = Color(0xFF1B1B16),
    surfaceVariant = Color(0xFFEAE8D8),
    onSurfaceVariant = Color(0xFF494739),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF6F4EA),
    surfaceContainer = Color(0xFFF1EFE3),
    surfaceContainerHigh = Color(0xFFEBE9DC),
    surfaceContainerHighest = Color(0xFFE5E3D6),
    outline = Color(0xFF7B7966),
    outlineVariant = Color(0xFFD3D1BF),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)
