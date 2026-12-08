package com.techullurgy.memecut.presentation.core.util

import androidx.compose.ui.graphics.ImageBitmap

expect suspend fun ImageBitmap.toByteArray(): ByteArray