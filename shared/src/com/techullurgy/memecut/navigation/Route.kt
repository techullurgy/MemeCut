package com.techullurgy.memecut.navigation

import kotlinx.serialization.Serializable

@Serializable data object MemeGallery: MemeCutNavKey

@Serializable data class MemeEditor(
    val templateId: String,
    val draftId: String
): MemeCutNavKey

/** Editor for a photo imported from the device; [imageKey] points to the copy kept in cache storage. */
@Serializable data class ImportedMemeEditor(
    val imageKey: String,
    val draftId: String
): MemeCutNavKey