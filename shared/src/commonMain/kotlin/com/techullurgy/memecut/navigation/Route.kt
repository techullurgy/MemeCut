package com.techullurgy.memecut.navigation

import kotlinx.serialization.Serializable

@Serializable data object MemeGallery: MemeCutNavKey

@Serializable data class MemeEditor(
    val templateId: String
): MemeCutNavKey