package com.techullurgy.memecut.data

import com.techullurgy.memecut.domain.MemeDraft
import com.techullurgy.memecut.domain.MemeDraftStore
import com.techullurgy.memecut.domain.MemeDraftText
import com.techullurgy.memecut.domain.SaveToStorageStrategy
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Singleton
import kotlin.uuid.Uuid

@Singleton
class DefaultMemeDraftStore(
    private val storage: SaveToStorageStrategy
) : MemeDraftStore {

    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private val serializer = ListSerializer(DraftDto.serializer())

    override suspend fun saveImportedImage(bytes: ByteArray): String {
        val key = "imported_${Uuid.random()}.img"
        storage.giveStorageHandle(key, persistent = true).write(bytes)
        return key
    }

    override suspend fun loadImportedImage(key: String): ByteArray? =
        runCatching { storage.giveStorageHandle(key, persistent = true).read() }.getOrNull()

    override suspend fun saveDraft(draft: MemeDraft) = mutex.withLock {
        writeAll(readAll().filterNot { it.id == draft.id } + draft.toDto())
    }

    override suspend fun loadDraft(id: String): MemeDraft? = mutex.withLock {
        readAll().firstOrNull { it.id == id }?.toDomain()
    }

    override suspend fun listDrafts(): List<MemeDraft> = mutex.withLock {
        readAll().map { it.toDomain() }.sortedByDescending { it.updatedAt }
    }

    override suspend fun deleteDraft(id: String) = mutex.withLock {
        val all = readAll()
        all.firstOrNull { it.id == id }?.imageKey?.let { key ->
            runCatching { storage.giveStorageHandle(key, persistent = true).delete() }
        }
        writeAll(all.filterNot { it.id == id })
    }

    private suspend fun readAll(): List<DraftDto> = runCatching {
        val bytes = storage.giveStorageHandle(INDEX_FILE, persistent = true).read() ?: return emptyList()
        json.decodeFromString(serializer, bytes.decodeToString())
    }.getOrDefault(emptyList())

    private suspend fun writeAll(drafts: List<DraftDto>) {
        runCatching {
            storage.giveStorageHandle(INDEX_FILE, persistent = true)
                .write(json.encodeToString(serializer, drafts).encodeToByteArray())
        }
    }

    private fun MemeDraft.toDto() = DraftDto(
        id, templateId, imageKey, updatedAt, exported,
        texts.map { TextDto(it.id, it.text, it.fontSizeSp, it.offsetRatioX, it.offsetRatioY, it.rotation, it.scale) }
    )

    private fun DraftDto.toDomain() = MemeDraft(
        id, templateId, imageKey,
        texts.map { MemeDraftText(it.id, it.text, it.fontSizeSp, it.offsetRatioX, it.offsetRatioY, it.rotation, it.scale) },
        updatedAt,
        exported
    )

    @Serializable
    private class DraftDto(
        val id: String,
        val templateId: String? = null,
        val imageKey: String? = null,
        val updatedAt: Long,
        val exported: Boolean = false,
        val texts: List<TextDto>
    )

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

    private companion object {
        const val INDEX_FILE = "drafts_index.json"
    }
}
