package com.techullurgy.memecut.presentation.meme_gallery

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as rowItems
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.ImageBitmap
import com.techullurgy.memecut.domain.MemeDraft
import memecut.shared.generated.resources.continue_editing
import memecut.shared.generated.resources.exported
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.ExtendedFloatingActionButton
import com.techullurgy.memecut.presentation.core.util.rememberImagePicker
import memecut.shared.generated.resources.import_photo
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.techullurgy.memecut.navigation.MemeGallery
import com.techullurgy.memecut.presentation.core.MemeTemplate
import com.techullurgy.memecut.presentation.core.memeTemplates
import com.techullurgy.memecut.ui.theme.AppThemeProvider
import com.techullurgy.memecut.ui.theme.MemeCutTheme
import memecut.shared.generated.resources.Res
import memecut.shared.generated.resources.meme_templates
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

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { picker.launch() }) {
                Text(stringResource(Res.string.import_photo))
            }
        },
        containerColor = AppThemeProvider.colors.backgroundColor,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppThemeProvider.colors.topBarColor,
                    scrolledContainerColor = AppThemeProvider.colors.topBarColor,
                    navigationIconContentColor = AppThemeProvider.colors.topBarContentColor,
                    titleContentColor = AppThemeProvider.colors.topBarContentColor,
                    actionIconContentColor = AppThemeProvider.colors.topBarContentColor,
                    subtitleContentColor = AppThemeProvider.colors.topBarContentColor
                ),
                title = {
                    Text(
                        text = stringResource(Res.string.meme_templates)
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(150.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalItemSpacing = 16.dp,
            contentPadding = PaddingValues(
                start = innerPadding.calculateLeftPadding(LayoutDirection.Ltr) + 8.dp,
                end = innerPadding.calculateRightPadding(LayoutDirection.Ltr) + 8.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 8.dp,
            )
        ) {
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
                Card(
                    onClick = {
                        onMemeTemplateSelect(memeTemplate)
                    },
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Image(
                        painter = painterResource(memeTemplate.drawable),
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth(),
                        contentDescription = null
                    )
                }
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(Res.string.continue_editing),
            color = AppThemeProvider.colors.contentColor
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowItems(items = drafts, key = { it.id }) { draft ->
                Card(
                    onClick = { onDraftSelect(draft) },
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.width(120.dp)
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
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                            )
                        }
                        Text(
                            text = "✕",
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .clickable { onDraftDelete(draft) }
                                .padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun MemeGalleryScreenPreview() {
    MemeCutTheme {
        MemeGalleryScreen(onMemeTemplateSelect = {})
    }
}