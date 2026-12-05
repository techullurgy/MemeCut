package com.techullurgy.memecut.domain

/**
 * Keeps imported images and in-progress edits (drafts) in internal/cache storage,
 * so they survive until the meme is exported or shared.
 */
interface MemeDraftStore {
    /** Saves an imported image and returns its key (file name). */
    suspend fun saveImportedImage(bytes: ByteArray): String
    suspend fun loadImportedImage(key: String): ByteArray?

    suspend fun saveDraft(sourceKey: String, draft: MemeDraft)
    suspend fun loadDraft(sourceKey: String): MemeDraft?
}

data class MemeDraft(val texts: List<MemeDraftText>)

data class MemeDraftText(
    val id: String,
    val text: String,
    val fontSizeSp: Float,
    val offsetRatioX: Float,
    val offsetRatioY: Float,
    val rotation: Float,
    val scale: Float
)
