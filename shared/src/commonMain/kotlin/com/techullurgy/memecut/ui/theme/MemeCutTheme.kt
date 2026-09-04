package com.techullurgy.memecut.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

interface AppThemeColors {
    val backgroundColor: Color
    val contentColor: Color
    val primaryButtonColor: Color
    val primaryButtonContentColor: Color
    val secondaryButtonColor: Color
    val secondaryButtonContentColor: Color
    val topBarColor: Color
    val topBarContentColor: Color
}

private object SingleThemeColors: AppThemeColors {
    override val backgroundColor: Color = Color.hsv(309f, .49f, .92f)
    override val contentColor: Color = Color.Black
    override val primaryButtonColor: Color = Color.hsv(309f, .81f, .86f)
    override val primaryButtonContentColor: Color = Color.hsv(309f, .94f, .92f)
    override val secondaryButtonColor: Color = primaryButtonContentColor
    override val secondaryButtonContentColor: Color = primaryButtonColor
    override val topBarColor: Color = Color.hsv(180f, .92f, .94f)
    override val topBarContentColor: Color = contentColor
}

private val LocalAppThemeColors = staticCompositionLocalOf<AppThemeColors> { SingleThemeColors }

object AppThemeProvider {
    val colors: AppThemeColors
        @Composable get() = LocalAppThemeColors.current
}

@Composable
fun MemeCutTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalAppThemeColors provides SingleThemeColors
    ) {
        MaterialTheme(
            colorScheme = DarkColorScheme,
            typography = Typography,
            content = content
        )
    }
}