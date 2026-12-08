package com.techullurgy.memecut.presentation.core.util

import androidx.compose.runtime.Composable

/** Opens the platform's image picker; the chosen image's raw bytes are delivered to `onPicked`. */
interface ImagePicker {
    fun launch()
}

@Composable
expect fun rememberImagePicker(onPicked: (ByteArray) -> Unit): ImagePicker
