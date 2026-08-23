package com.techullurgy.memecut.presentation.core

import androidx.compose.runtime.Stable
import org.jetbrains.compose.resources.DrawableResource

@Stable
data class MemeTemplate(
    val id: String,
    val drawable: DrawableResource
)