package com.techullurgy.memecut.presentation.meme_gallery

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as rowItems
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import com.techullurgy.memecut.domain.MemeDraft
import com.techullurgy.memecut.presentation.core.util.rememberImagePicker
import com.techullurgy.memecut.ui.theme.icons.icon_add_photo
import com.techullurgy.memecut.ui.theme.icons.icon_close
import memecut.shared.generated.resources.continue_editing
import memecut.shared.generated.resources.delete_text
import memecut.shared.generated.resources.exported
import memecut.shared.generated.resources.import_photo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.techullurgy.memecut.presentation.core.MemeTemplate
import com.techullurgy.memecut.presentation.core.memeTemplates
import com.techullurgy.memecut.ui.theme.MemeCutTheme
import com.techullurgy.memecut.ui.theme.icons.icon_sparkle
import memecut.shared.generated.resources.Res
import memecut.shared.generated.resources.app_name
import memecut.shared.generated.resources.gallery_headline
import memecut.shared.generated.resources.gallery_subtitle
import memecut.shared.generated.resources.meme_templates
import memecut.shared.generated.resources.templates_count
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MemeGalleryScreen(
    onMemeTemplateSelect: (MemeTemplate) -> Unit,
    onImageImported: (ByteArray) -> Unit = {},
    drafts: List<MemeDraft> = emptyList(),
    onDraftSelect: (MemeDraft) -> Unit = {},
    onDraftDelete: (MemeDraft) -> Unit = {},
    loadImportedImage: suspend (String) -> ImageBitmap? = { null }
) {
    val picker = rememberImagePicker(onPicked = onImageImported)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        // Decorative brand glow behind the header.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Content is capped on very wide windows (desktop / web / tablets landscape).
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(160.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalItemSpacing = 14.dp,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            modifier = Modifier
                .widthIn(max = 1240.dp)
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            item(span = StaggeredGridItemSpan.FullLine, key = "header") {
                GalleryHeader(count = memeTemplates.size)
            }
            if (drafts.isNotEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine, key = "drafts") {
                    DraftsRow(
                        drafts = drafts,
                        onDraftSelect = onDraftSelect,
                        onDraftDelete = onDraftDelete,
                        loadImportedImage = loadImportedImage
                    )
                }
            }
            items(
                items = memeTemplates,
                key = { it.id }
            ) { memeTemplate ->
                TemplateCard(
                    template = memeTemplate,
                    onClick = { onMemeTemplateSelect(memeTemplate) }
                )
            }
            item(span = StaggeredGridItemSpan.FullLine, key = "footer") {
                Spacer(Modifier.height(96.dp)) // room for the floating action button
            }
        }

        ExtendedFloatingActionButton(
            onClick = { picker.launch() },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape,
            icon = { Icon(icon_add_photo, contentDescription = null) },
            text = {
                Text(
                    stringResource(Res.string.import_photo),
                    style = MaterialTheme.typography.labelLarge
                )
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
        )
    }
}

@Composable
private fun GalleryHeader(count: Int) {
    Column(
        modifier = Modifier.padding(top = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon_sparkle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = stringResource(Res.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.gallery_headline),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(Res.string.gallery_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(max = 520.dp)
        )
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(Res.string.meme_templates),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = stringResource(Res.string.templates_count, count),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun DraftsRow(
    drafts: List<MemeDraft>,
    onDraftSelect: (MemeDraft) -> Unit,
    onDraftDelete: (MemeDraft) -> Unit,
    loadImportedImage: suspend (String) -> ImageBitmap?
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(bottom = 20.dp)
    ) {
        Text(
            text = stringResource(Res.string.continue_editing),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowItems(items = drafts, key = { it.id }) { draft ->
                Surface(
                    onClick = { onDraftSelect(draft) },
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.width(132.dp)
                ) {
                    Box {
                        val template = remember(draft.templateId) {
                            memeTemplates.firstOrNull { it.id == draft.templateId }
                        }
                        val imported by produceState<ImageBitmap?>(null, draft.imageKey) {
                            value = draft.imageKey?.let { loadImportedImage(it) }
                        }
                        when {
                            template != null -> Image(
                                painter = painterResource(template.drawable),
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier.fillMaxWidth(),
                                contentDescription = null
                            )
                            imported != null -> Image(
                                bitmap = imported!!,
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier.fillMaxWidth(),
                                contentDescription = null
                            )
                        }
                        if (draft.exported) {
                            Text(
                                text = stringResource(Res.string.exported),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .clickable { onDraftDelete(draft) }
                        ) {
                            Icon(
                                imageVector = icon_close,
                                contentDescription = stringResource(Res.string.delete_text),
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateCard(
    template: MemeTemplate,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.96f
            isHovered -> 1.025f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f)
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (isHovered || isPressed) 2.dp else 1.dp,
            color = if (isHovered || isPressed) {
                MaterialTheme.colorScheme.primary
            } else MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = if (isHovered) 8.dp else 0.dp,
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        Image(
            painter = painterResource(template.drawable),
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth(),
            contentDescription = null
        )
    }
}

@Preview
@Composable
private fun MemeGalleryScreenPreview() {
    MemeCutTheme {
        MemeGalleryScreen(onMemeTemplateSelect = {})
    }
}
