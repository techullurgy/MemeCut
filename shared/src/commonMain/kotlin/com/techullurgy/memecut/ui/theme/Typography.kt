package com.techullurgy.memecut.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

internal val Typography: Typography
    @Composable get() {
        val family = Fonts.Manrope
        fun style(weight: FontWeight, size: Int, line: Int, spacing: Float = 0f) = TextStyle(
            fontFamily = family,
            fontWeight = weight,
            fontSize = size.sp,
            lineHeight = line.sp,
            letterSpacing = spacing.sp
        )
        return Typography(
            displayLarge = style(FontWeight.ExtraBold, 48, 52, -1.5f),
            displayMedium = style(FontWeight.ExtraBold, 40, 44, -1f),
            displaySmall = style(FontWeight.Bold, 32, 36, -0.5f),
            headlineLarge = style(FontWeight.Bold, 30, 36, -0.5f),
            headlineMedium = style(FontWeight.Bold, 26, 32, -0.3f),
            headlineSmall = style(FontWeight.Bold, 22, 28),
            titleLarge = style(FontWeight.Bold, 20, 26),
            titleMedium = style(FontWeight.SemiBold, 16, 22, 0.1f),
            titleSmall = style(FontWeight.SemiBold, 14, 20, 0.1f),
            bodyLarge = style(FontWeight.Normal, 16, 24, 0.2f),
            bodyMedium = style(FontWeight.Normal, 14, 20, 0.2f),
            bodySmall = style(FontWeight.Normal, 12, 16, 0.3f),
            labelLarge = style(FontWeight.SemiBold, 15, 20, 0.2f),
            labelMedium = style(FontWeight.SemiBold, 12, 16, 0.4f),
            labelSmall = style(FontWeight.SemiBold, 11, 16, 0.5f),
        )
    }
