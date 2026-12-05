package com.techullurgy.memecut.presentation.meme_editor

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.techullurgy.memecut.presentation.meme_editor.components.BottomBar
import com.techullurgy.memecut.presentation.meme_editor.components.ConfirmationDialog
import com.techullurgy.memecut.presentation.meme_editor.components.ConfirmationDialogConfig
import com.techullurgy.memecut.presentation.meme_editor.components.DraggableContainer
import com.techullurgy.memecut.presentation.meme_editor.core.MemeEditorAction
import com.techullurgy.memecut.presentation.meme_editor.core.MemeEditorState
import com.techullurgy.memecut.ui.theme.icons.arrow_back
import kotlinx.coroutines.launch
import memecut.shared.generated.resources.Res
import memecut.shared.generated.resources.cancel
import memecut.shared.generated.resources.leave
import memecut.shared.generated.resources.leave_editor_message
import memecut.shared.generated.resources.leave_editor_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun MemeEditorScreen(
    source: MemeSource,
    draftId: String,
    onGoBack: () -> Unit,
) {
    val viewModel: MemeEditorViewModel = koinViewModel()

    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(draftId) {
        viewModel.onAction(MemeEditorAction.OnSourceOpened(draftId, source.templateId, source.imageKey))
    }

    LaunchedEffect(state.hasLeftEditor) {
        if(state.hasLeftEditor) {
            onGoBack()
        }
    }

    MemeEditorScreen(
        source = source,
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun MemeEditorScreen(
    source: MemeSource,
    state: MemeEditorState,
    onAction: (MemeEditorAction) -> Unit,
) {

    val layer = rememberGraphicsLayer()

    val scope = rememberCoroutineScope()

    NavigationBackHandler(
        state = rememberNavigationEventState(object : NavigationEventInfo() {}),
        isBackEnabled = !state.isLeavingWithoutSaving
    ) {
        onAction(MemeEditorAction.OnGoBackClick)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures {
                    onAction(MemeEditorAction.OnTapOutsideSelectedText)
                }
            },
        bottomBar = {
            BottomBar(
                onAddTextClick = {
                    onAction(MemeEditorAction.OnAddTextClick)
                },
                onSaveClick = {
                    scope.launch {
                        val bitmap = layer.toImageBitmap()
                        onAction(MemeEditorAction.OnShareMemeClick(bitmap))
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val windowSize = LocalWindowInfo.current.containerSize

            Box(
                modifier = Modifier
                    .drawWithContent {
                        layer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(layer)
                    }
            ) {
                Image(
                    painter = source.painter(),
                    contentDescription = null,
                    modifier = Modifier
                        .then(
                            if(windowSize.width > windowSize.height) {
                                Modifier.fillMaxHeight()
                            } else Modifier.fillMaxWidth()
                        )
                        .onSizeChanged {
                            onAction(MemeEditorAction.OnContainerSizeChange(it))
                        },
                    contentScale = if(windowSize.width > windowSize.height) {
                        ContentScale.FillHeight
                    } else ContentScale.FillWidth
                )
                DraggableContainer(
                    children = state.memeTexts,
                    textBoxInteractionState = state.textBoxInteractionState,
                    onChildTransformChanged = { id, offset, rotation, scale ->
                        onAction(MemeEditorAction.OnMemeTextTransformChange(
                            id = id,
                            offset = offset,
                            rotation = rotation,
                            scale = scale
                        ))
                    },
                    onChildClick = {
                        onAction(MemeEditorAction.OnSelectMemeText(it))
                    },
                    onChildDoubleClick = {
                        onAction(MemeEditorAction.OnEditMemeText(it))
                    },
                    onChildTextChange = { id, text ->
                        onAction(MemeEditorAction.OnMemeTextChange(id, text))
                    },
                    onChildDeleteClick = {
                        onAction(MemeEditorAction.OnDeleteMemeTextClick(it))
                    },
                    modifier = Modifier
                        .matchParentSize()
                )
            }

            IconButton(
                onClick = {
                    onAction(MemeEditorAction.OnGoBackClick)
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = arrow_back,
                    contentDescription = "Back"
                )
            }
        }
    }

    if(state.isLeavingWithoutSaving) {
        ConfirmationDialog(
            config = ConfirmationDialogConfig(
                title = stringResource(Res.string.leave_editor_title),
                message = stringResource(Res.string.leave_editor_message),
                confirmButtonText = stringResource(Res.string.leave),
                cancelButtonText = stringResource(Res.string.cancel),
                confirmButtonColor = MaterialTheme.colorScheme.secondary
            ),
            onConfirm = {
                onAction(MemeEditorAction.OnConfirmLeaveWithoutSaving)
            },
            onDismiss = {
                onAction(MemeEditorAction.OnDismissLeaveWithoutSaving)
            }
        )
    }
}