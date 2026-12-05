package com.techullurgy.memecut.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Composable
internal fun <T: MemeCutNavKey> Nav3App(
    initialRoute: T,
) {
    val backStack = rememberNavBackStack(savedStateConfig, initialRoute)

    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<MemeGallery> {
                MemeGalleryScreen(
                    onMemeTemplateSelect = {
                        backStack.add(MemeEditor(it.id))
                    }
                )
            }
            entry<MemeEditor> {
                val templateId = it.templateId
                val template = remember(templateId) {
                    memeTemplates.first { t -> t.id == templateId }
                }
                MemeEditorScreen(
                    template = template,
                    onGoBack = { backStack.removeLastOrNull() }
                )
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