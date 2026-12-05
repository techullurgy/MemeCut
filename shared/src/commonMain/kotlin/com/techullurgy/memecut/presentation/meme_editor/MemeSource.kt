package com.techullurgy.memecut.presentation.meme_editor

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import com.techullurgy.memecut.presentation.core.MemeTemplate
import org.jetbrains.compose.resources.painterResource

/** The image being edited: a bundled template or a photo imported from the device. */
internal sealed interface MemeSource {
    val templateId: String?
    val imageKey: String?

    @Composable
    fun painter(): Painter

    data class Template(val template: MemeTemplate) : MemeSource {
        override val templateId get() = template.id
        override val imageKey: String? get() = null

        @Composable
        override fun painter(): Painter = painterResource(template.drawable)
    }

    class Imported(override val imageKey: String, private val image: ImageBitmap) : MemeSource {
        override val templateId: String? get() = null

        @Composable
        override fun painter(): Painter = androidx.compose.runtime.remember(image) { BitmapPainter(image) }
    }
}
