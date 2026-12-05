package com.techullurgy.memecut.presentation.meme_gallery

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.runtime.rememberCoroutineScope
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.launch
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
    onImageImported: (ByteArray) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val picker = rememberFilePickerLauncher(type = FileKitType.Image) { file ->
        if (file != null) {
            scope.launch {
                onImageImported(file.readBytes())
            }
        }
    }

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

@Preview
@Composable
private fun MemeGalleryScreenPreview() {
    MemeCutTheme {
        MemeGalleryScreen {  }
    }
}