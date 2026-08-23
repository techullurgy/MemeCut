package com.techullurgy.memecut.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import memecut.shared.generated.resources.Res
import memecut.shared.generated.resources.impact
import memecut.shared.generated.resources.manrope
import org.jetbrains.compose.resources.Font

internal object Fonts {
    val Manrope @Composable get() = FontFamily(
        Font(
            resource = Res.font.manrope,
            weight = FontWeight.Normal
        )
    )

    val Impact @Composable get() = FontFamily(
        Font(
            resource = Res.font.impact,
            weight = FontWeight.Normal
        )
    )
}