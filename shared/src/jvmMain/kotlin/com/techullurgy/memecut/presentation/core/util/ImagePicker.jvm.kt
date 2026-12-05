package com.techullurgy.memecut.presentation.core.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
actual fun rememberImagePicker(onPicked: (ByteArray) -> Unit): ImagePicker {
    val scope = rememberCoroutineScope()
    val currentOnPicked by rememberUpdatedState(onPicked)

    return remember {
        object : ImagePicker {
            override fun launch() {
                scope.launch {
                    val bytes = withContext(Dispatchers.IO) {
                        val dialog = FileDialog(null as Frame?, "Choose image", FileDialog.LOAD).apply {
                            setFilenameFilter { _, name ->
                                name.lowercase().substringAfterLast('.') in setOf("png", "jpg", "jpeg", "webp", "bmp", "gif")
                            }
                            isVisible = true // blocks until closed
                        }
                        val name = dialog.file ?: return@withContext null
                        runCatching { File(dialog.directory, name).readBytes() }.getOrNull()
                    }
                    if (bytes != null) currentOnPicked(bytes)
                }
            }
        }
    }
}
