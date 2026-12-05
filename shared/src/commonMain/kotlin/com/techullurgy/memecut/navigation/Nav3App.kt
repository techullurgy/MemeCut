package com.techullurgy.memecut.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.techullurgy.memecut.domain.MemeDraft
import kotlin.time.Clock
import kotlin.uuid.Uuid
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.techullurgy.memecut.presentation.core.memeTemplates
import com.techullurgy.memecut.presentation.meme_editor.MemeEditorScreen
import com.techullurgy.memecut.presentation.meme_gallery.MemeGalleryScreen
import com.techullurgy.memecut.domain.MemeDraftStore
import com.techullurgy.memecut.presentation.meme_editor.MemeSource
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.koin.compose.koinInject
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Composable
internal fun <T: MemeCutNavKey> Nav3App(
    initialRoute: T,
) {
    val backStack = rememberNavBackStack(savedStateConfig, initialRoute)
    val draftStore: MemeDraftStore = koinInject()
    val scope = rememberCoroutineScope()
    var drafts by remember { mutableStateOf(emptyList<MemeDraft>()) }

    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<MemeGallery> {
                // Reloaded each time the gallery (re)enters composition, e.g. when coming back from the editor.
                LaunchedEffect(Unit) { drafts = draftStore.listDrafts() }
                MemeGalleryScreen(
                    onMemeTemplateSelect = {
                        backStack.add(MemeEditor(it.id, Uuid.random().toString()))
                    },
                    drafts = drafts,
                    onDraftSelect = { draft ->
                        backStack.add(
                            if (draft.templateId != null) MemeEditor(draft.templateId, draft.id)
                            else ImportedMemeEditor(draft.imageKey!!, draft.id)
                        )
                    },
                    onDraftDelete = { draft ->
                        scope.launch {
                            draftStore.deleteDraft(draft.id)
                            drafts = draftStore.listDrafts()
                        }
                    },
                    loadImportedImage = { key ->
                        draftStore.loadImportedImage(key)
                            ?.let { bytes -> runCatching { bytes.decodeToImageBitmap() }.getOrNull() }
                    },
                    onImageImported = { bytes ->
                        scope.launch {
                            // Keep a private copy so the edit survives the picker's temporary access.
                            val key = draftStore.saveImportedImage(bytes)
                            val draftId = Uuid.random().toString()
                            // Register right away so the photo can't end up orphaned in storage.
                            draftStore.saveDraft(MemeDraft(
                                id = draftId, templateId = null, imageKey = key, texts = emptyList(),
                                updatedAt = Clock.System.now().toEpochMilliseconds()
                            ))
                            backStack.add(ImportedMemeEditor(key, draftId))
                        }
                    }
                )
            }
            entry<MemeEditor> {
                val templateId = it.templateId
                val template = remember(templateId) {
                    memeTemplates.first { t -> t.id == templateId }
                }
                MemeEditorScreen(
                    source = MemeSource.Template(template),
                    draftId = it.draftId,
                    onGoBack = { backStack.removeLastOrNull() }
                )
            }
            entry<ImportedMemeEditor> {
                val key = it.imageKey
                val bitmap by produceState<ImageBitmap?>(null, key) {
                    value = draftStore.loadImportedImage(key)
                        ?.let { bytes -> runCatching { bytes.decodeToImageBitmap() }.getOrNull() }
                }
                bitmap?.let { image ->
                    MemeEditorScreen(
                        source = MemeSource.Imported(key, image),
                        draftId = it.draftId,
                        onGoBack = { backStack.removeLastOrNull() }
                    )
                }
            }
        }
    )
}

@OptIn(ExperimentalSerializationApi::class)
private val savedStateConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclassesOfSealed<MemeCutNavKey>()
        }
    }
}