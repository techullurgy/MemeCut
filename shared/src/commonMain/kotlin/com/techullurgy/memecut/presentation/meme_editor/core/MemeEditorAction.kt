package com.techullurgy.memecut.presentation.meme_editor.core

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntSize

sealed interface MemeEditorAction {
    data class OnSourceOpened(val draftId: String, val templateId: String?, val imageKey: String?): MemeEditorAction
    data object OnGoBackClick: MemeEditorAction
    data object OnConfirmLeaveWithoutSaving: MemeEditorAction
    data object OnDismissLeaveWithoutSaving: MemeEditorAction

    data class OnShareMemeClick(val imageBitmap: ImageBitmap) : MemeEditorAction
    data object OnTapOutsideSelectedText: MemeEditorAction

    data object OnAddTextClick: MemeEditorAction
    data class OnSelectMemeText(val id: String): MemeEditorAction
    data class OnEditMemeText(val id: String): MemeEditorAction
    data class OnMemeTextChange(val id: String, val text: String): MemeEditorAction
    data class OnDeleteMemeTextClick(val id: String): MemeEditorAction

    data class OnMemeTextTransformChange(
        val id: String,
        val offset: Offset,
        val rotation: Float,
        val scale: Float
    ): MemeEditorAction

    data class OnContainerSizeChange(val size: IntSize): MemeEditorAction
}