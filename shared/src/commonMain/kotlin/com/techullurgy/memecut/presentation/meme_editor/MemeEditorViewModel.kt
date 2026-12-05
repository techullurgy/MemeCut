package com.techullurgy.memecut.presentation.meme_editor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techullurgy.memecut.domain.MemeExporter
import com.techullurgy.memecut.presentation.core.util.PlatformShareSheet
import com.techullurgy.memecut.presentation.core.util.toByteArray
import com.techullurgy.memecut.presentation.meme_editor.core.MemeEditorAction
import com.techullurgy.memecut.presentation.meme_editor.core.MemeEditorState
import com.techullurgy.memecut.presentation.meme_editor.core.MemeText
import com.techullurgy.memecut.presentation.meme_editor.core.TextBoxInteractionState
import androidx.compose.ui.unit.sp
import com.techullurgy.memecut.domain.MemeDraft
import com.techullurgy.memecut.domain.MemeDraftStore
import com.techullurgy.memecut.domain.MemeDraftText
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import kotlin.uuid.Uuid

@OptIn(FlowPreview::class)
@KoinViewModel
internal class MemeEditorViewModel(
    private val memeExporter: MemeExporter,
    private val shareSheet: PlatformShareSheet,
    private val draftStore: MemeDraftStore
) : ViewModel() {

    private var sourceKey: String? = null
    private var autosaveJob: Job? = null

    /** Restores the cached draft for [key] and then keeps saving edits to cache storage. */
    private fun openSource(key: String) {
        if (sourceKey == key) return
        sourceKey = key
        autosaveJob?.cancel()
        viewModelScope.launch {
            draftStore.loadDraft(key)?.let { draft ->
                _state.update { it.copy(memeTexts = draft.texts.map { t ->
                    MemeText(t.id, t.text, t.fontSizeSp.sp, t.offsetRatioX, t.offsetRatioY, t.rotation, t.scale)
                }) }
            }
            autosaveJob = launch {
                _state
                    .map { it.memeTexts }
                    .distinctUntilChanged()
                    .drop(1)
                    .debounce(500)
                    .collect { texts ->
                        draftStore.saveDraft(key, MemeDraft(texts.map { t ->
                            MemeDraftText(t.id, t.text, t.fontSize.value, t.offsetRatioX, t.offsetRatioY, t.rotation, t.scale)
                        }))
                    }
            }
        }
    }

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(MemeEditorState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                /** Load initial data here **/
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MemeEditorState()
        )

    fun onAction(action: MemeEditorAction) {
        when (action) {
            is MemeEditorAction.OnSourceOpened -> openSource(action.sourceKey)
            MemeEditorAction.OnAddTextClick -> addText()
            MemeEditorAction.OnConfirmLeaveWithoutSaving -> confirmLeave()
            is MemeEditorAction.OnContainerSizeChange -> updateContainerSize(action.size)
            is MemeEditorAction.OnDeleteMemeTextClick -> deleteMemeText(action.id)
            MemeEditorAction.OnDismissLeaveWithoutSaving -> dismissConfirmLeaveDialog()
            is MemeEditorAction.OnEditMemeText -> editMemeText(action.id)
            MemeEditorAction.OnGoBackClick -> attemptToGoBack()
            is MemeEditorAction.OnMemeTextChange -> updateMemeText(action.id, action.text)
            is MemeEditorAction.OnMemeTextTransformChange -> transformMemeText(
                id = action.id,
                offset = action.offset,
                rotation = action.rotation,
                scale = action.scale
            )

            is MemeEditorAction.OnShareMemeClick -> shareMeme(action.imageBitmap)
            is MemeEditorAction.OnSelectMemeText -> selectMemeText(action.id)
            MemeEditorAction.OnTapOutsideSelectedText -> unselectMemeText()
        }
    }

    private fun shareMeme(memeBitmap: ImageBitmap) {
        viewModelScope.launch {
            val memeBytes = async(Dispatchers.Default) { memeBitmap.toByteArray() }

            memeExporter
                .exportMeme(memeBytes = memeBytes.await())
                .onSuccess {
                    shareSheet.shareFile(it)
                }
                .onFailure {
                    it.printStackTrace()
                }
        }
    }

    private fun dismissConfirmLeaveDialog() {
        _state.update { it.copy(
            isLeavingWithoutSaving = false
        ) }
    }

    private fun confirmLeave() {
        _state.update { it.copy(
            hasLeftEditor = true
        ) }
    }

    private fun attemptToGoBack() {
        if(state.value.memeTexts.isEmpty()) {
            _state.update { it.copy(
                hasLeftEditor = true
            ) }
        } else {
            _state.update { it.copy(
                isLeavingWithoutSaving = true
            ) }
        }
    }

    private fun transformMemeText(
        id: String,
        offset: Offset,
        rotation: Float,
        scale: Float
    ) {
        _state.update {
            val (width, height) = it.templateSize
            it.copy(
                memeTexts = it.memeTexts.map { memeText ->
                    if (memeText.id == id) {
                        memeText.copy(
                            offsetRatioX = offset.x / width,
                            offsetRatioY = offset.y / height,
                            rotation = rotation,
                            scale = scale
                        )
                    } else memeText
                }
            )
        }
    }

    private fun unselectMemeText() {
        _state.update {
            it.copy(
                textBoxInteractionState = TextBoxInteractionState.None
            )
        }
    }

    private fun addText() {
        val id = Uuid.random().toString()

        val memeText = MemeText(
            id = id,
            text = "TAP TO EDIT",
            offsetRatioX = 0.25f,
            offsetRatioY = 0.25f,
        )

        _state.update {
            it.copy(
                memeTexts = it.memeTexts + memeText,
                textBoxInteractionState = TextBoxInteractionState.Selected(id)
            )
        }
    }

    private fun deleteMemeText(id: String) {
        _state.update {
            it.copy(
                memeTexts = it.memeTexts.filter { memeText ->
                    memeText.id != id
                }
            )
        }
    }

    private fun selectMemeText(id: String) {
        _state.update {
            it.copy(
                textBoxInteractionState = TextBoxInteractionState.Selected(id)
            )
        }
    }

    private fun updateMemeText(id: String, text: String) {
        _state.update {
            it.copy(
                memeTexts = it.memeTexts.map { memeText ->
                    if (memeText.id == id) {
                        memeText.copy(text = text)
                    } else memeText
                }
            )
        }
    }

    private fun editMemeText(id: String) {
        _state.update {
            it.copy(
                textBoxInteractionState = TextBoxInteractionState.Editing(id)
            )
        }
    }

    private fun updateContainerSize(size: IntSize) {
        _state.update {
            it.copy(
                templateSize = size
            )
        }
    }
}