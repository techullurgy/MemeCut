package com.techullurgy.memecut.data

import com.techullurgy.memecut.domain.MemeDraft
import com.techullurgy.memecut.domain.MemeDraftStore
import com.techullurgy.memecut.domain.MemeDraftText
import com.techullurgy.memecut.domain.SaveToStorageStrategy
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Singleton
import kotlin.uuid.Uuid

@Singleton
class DefaultMemeDraftStore(
    private val storage: SaveToStorageStrategy
) : MemeDraftStore {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun saveImportedImage(bytes: ByteArray): String {
        val key = "imported_${Uuid.random()}.img"
        storage.giveStorageHandle(key).write(bytes)
        return key
    }

    override suspend fun loadImportedImage(key: String): ByteArray? =
        runCatching { storage.giveStorageHandle(key).read() }.getOrNull()

    override suspend fun saveDraft(sourceKey: String, draft: MemeDraft) {
        val dto = DraftDto(draft.texts.map {
            TextDto(it.id, it.text, it.fontSizeSp, it.offsetRatioX, it.offsetRatioY, it.rotation, it.scale)
        })
        runCatching {
            storage.giveStorageHandle(draftFile(sourceKey))
                .write(json.encodeToString(DraftDto.serializer(), dto).encodeToByteArray())
        }
    }

    override suspend fun loadDraft(sourceKey: String): MemeDraft? = runCatching {
        val bytes = storage.giveStorageHandle(draftFile(sourceKey)).read() ?: return null
        val dto = json.decodeFromString(DraftDto.serializer(), bytes.decodeToString())
        MemeDraft(dto.texts.map {
            MemeDraftText(it.id, it.text, it.fontSizeSp, it.offsetRatioX, it.offsetRatioY, it.rotation, it.scale)
        })
    }.getOrNull()

    private fun draftFile(sourceKey: String) = "draft_$sourceKey.json"

    @Serializable
    private class DraftDto(val texts: List<TextDto>)

    @Serializable
    private class TextDto(
        val id: String,
        val text: String,
        val fontSizeSp: Float,
        val offsetRatioX: Float,
        val offsetRatioY: Float,
        val rotation: Float,
        val scale: Float
    )
}
