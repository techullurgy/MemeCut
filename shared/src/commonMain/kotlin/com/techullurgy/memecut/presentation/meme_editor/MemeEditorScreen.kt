package com.techullurgy.memecut.presentation.meme_editor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.unit.dp
import com.techullurgy.memecut.presentation.meme_editor.components.SidePanel
import memecut.shared.generated.resources.back
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.techullurgy.memecut.presentation.core.MemeTemplate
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
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun MemeEditorScreen(
    template: MemeTemplate,
    onGoBack: () -> Unit,
) {
    val viewModel: MemeEditorViewModel = koinViewModel()

    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.hasLeftEditor) {
        if(state.hasLeftEditor) {
            onGoBack()
        }
    }

    MemeEditorScreen(
        template = template,
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun MemeEditorScreen(
    template: MemeTemplate,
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

    val onShare: () -> Unit = {
        scope.launch {
            val bitmap = layer.toImageBitmap()
            onAction(MemeEditorAction.OnShareMemeClick(bitmap))
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        // Adaptive: wide windows get a persistent side panel, narrow ones a floating bottom bar.
        val isWide = maxWidth >= 840.dp && maxWidth > maxHeight

        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures {
                        onAction(MemeEditorAction.OnTapOutsideSelectedText)
                    }
                },
            bottomBar = {
                if (!isWide) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        BottomBar(
                            onAddTextClick = { onAction(MemeEditorAction.OnAddTextClick) },
                            onSaveClick = onShare
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    MemeCanvas(
                        template = template,
                        state = state,
                        layer = layer,
                        onAction = onAction,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 64.dp,
                                bottom = 8.dp
                            )
                    )

                    FilledTonalIconButton(
                        onClick = { onAction(MemeEditorAction.OnGoBackClick) },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Icon(
                            imageVector = arrow_back,
                            contentDescription = stringResource(Res.string.back)
                        )
                    }
                }

                if (isWide) {
                    SidePanel(
                        onAddTextClick = { onAction(MemeEditorAction.OnAddTextClick) },
                        onSaveClick = onShare,
                        modifier = Modifier
                            .width(320.dp)
                            .padding(top = 16.dp, end = 16.dp, bottom = 16.dp)
                    )
                }
            }
        }
    }

    if(state.isLeavingWithoutSaving) {
        ConfirmationDialog(
            config = ConfirmationDialogConfig(
                title = stringResource(Res.string.leave_editor_title),
                message = stringResource(Res.string.leave_editor_message),
                confirmButtonText = stringResource(Res.string.leave),
                cancelButtonText = stringResource(Res.string.cancel)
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

/**
 * The meme itself: fitted (preserving aspect ratio) into whatever space is available,
 * with rounded corners and a soft shadow. Only the inner box is captured for export, so the
 * shared image is never clipped or shadowed.
 */
@Composable
private fun MemeCanvas(
    template: MemeTemplate,
    state: MemeEditorState,
    layer: GraphicsLayer,
    onAction: (MemeEditorAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val painter = painterResource(template.drawable)
    val intrinsic = painter.intrinsicSize
    val ratio = if (intrinsic.isSpecified && intrinsic.height > 0f) {
        intrinsic.width / intrinsic.height
    } else null

    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val fitsWidth = ratio == null || maxWidth / maxHeight < ratio

        Box(
            modifier = Modifier
                .then(if (fitsWidth) Modifier.fillMaxWidth() else Modifier.fillMaxHeight())
                .then(if (ratio != null) Modifier.aspectRatio(ratio) else Modifier)
                .shadow(24.dp, MaterialTheme.shapes.large)
                .clip(MaterialTheme.shapes.large)
        ) {
            Box(
                modifier = Modifier.drawWithContent {
                    layer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(layer)
                }
            ) {
                Image(
                    painter = painter,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged {
                            onAction(MemeEditorAction.OnContainerSizeChange(it))
                        },
                    contentScale = ContentScale.FillWidth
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
                    onChildClick = { onAction(MemeEditorAction.OnSelectMemeText(it)) },
                    onChildDoubleClick = { onAction(MemeEditorAction.OnEditMemeText(it)) },
                    onChildTextChange = { id, text ->
                        onAction(MemeEditorAction.OnMemeTextChange(id, text))
                    },
                    onChildDeleteClick = { onAction(MemeEditorAction.OnDeleteMemeTextClick(it)) },
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}
