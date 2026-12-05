package com.techullurgy.memecut.domain

/**
 * Keeps imported images and unexported drafts in internal/cache storage, so an edit
 * can be resumed later from the gallery until it is exported/shared or deleted.
 */
interface MemeDraftStore {
    /** Saves an imported image and returns its key (file name). */
    suspend fun saveImportedImage(bytes: ByteArray): String
    suspend fun loadImportedImage(key: String): ByteArray?

    suspend fun saveDraft(draft: MemeDraft)
    suspend fun loadDraft(id: String): MemeDraft?

    /** All saved drafts, most recently edited first. */
    suspend fun listDrafts(): List<MemeDraft>

    /** Removes the draft and, for imported photos, its cached image. */
    suspend fun deleteDraft(id: String)
}

/** Exactly one of [templateId] / [imageKey] is set. */
data class MemeDraft(
    val id: String,
    val templateId: String?,
    val imageKey: String?,
    val texts: List<MemeDraftText>,
    val updatedAt: Long,
    /** True once the meme was exported/shared; kept so a cancelled share never loses work. */
    val exported: Boolean = false
)

data class MemeDraftText(
    val id: String,
    val text: String,
    val fontSizeSp: Float,
    val offsetRatioX: Float,
    val offsetRatioY: Float,
    val rotation: Float,
    val scale: Float
)
