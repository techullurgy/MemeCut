package com.techullurgy.memecut.presentation.meme_editor.core

import androidx.compose.runtime.Stable
import androidx.compose.ui.unit.IntSize

@Stable
internal data class MemeEditorState(
    val templateSize: IntSize = IntSize.Zero,
    val isLeavingWithoutSaving: Boolean = false,
    val textBoxInteractionState: TextBoxInteractionState = TextBoxInteractionState.None,
    val memeTexts: List<MemeText> = listOf(),
    val hasLeftEditor: Boolean = false
)