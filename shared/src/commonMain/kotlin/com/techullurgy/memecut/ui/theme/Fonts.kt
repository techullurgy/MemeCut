package com.techullurgy.memecut.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import memecut.shared.generated.resources.Res
import memecut.shared.generated.resources.impact
import memecut.shared.generated.resources.manrope
import org.jetbrains.compose.resources.Font

internal object Fonts {
    @OptIn(ExperimentalTextApi::class)
    val Manrope: FontFamily
        @Composable get() {
            val weights = listOf(
                FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold,
                FontWeight.Bold, FontWeight.ExtraBold
            )
            val fonts = weights.map { w ->
                Font(
                    resource = Res.font.manrope,
                    weight = w,
                    variationSettings = FontVariation.Settings(FontVariation.weight(w.weight))
                )
            }
            return remember(fonts) { FontFamily(fonts) }
        }

    val Impact @Composable get() = FontFamily(
        Font(
            resource = Res.font.impact,
            weight = FontWeight.Normal
        )
    )
}
