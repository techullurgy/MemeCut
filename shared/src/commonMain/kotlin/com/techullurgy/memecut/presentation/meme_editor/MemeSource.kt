package com.techullurgy.memecut.presentation.meme_editor

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import com.techullurgy.memecut.presentation.core.MemeTemplate
import org.jetbrains.compose.resources.painterResource

/** The image being edited: a bundled template or a photo imported from the device. */
internal sealed interface MemeSource {
    /** Stable key used to store/restore drafts for this image. */
    val key: String

    @Composable
    fun painter(): Painter

    data class Template(val template: MemeTemplate) : MemeSource {
        override val key get() = template.id

        @Composable
        override fun painter(): Painter = painterResource(template.drawable)
    }

    class Imported(override val key: String, private val image: ImageBitmap) : MemeSource {
        @Composable
        override fun painter(): Painter = androidx.compose.runtime.remember(image) { BitmapPainter(image) }
    }
}
