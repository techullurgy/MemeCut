package com.techullurgy.memecut.data

import android.content.Context
import com.techullurgy.memecut.domain.SaveToStorageStrategy
import com.techullurgy.memecut.domain.StorageHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Singleton
import java.io.File

@Singleton
actual class CacheStorageStrategy(
    private val context: Context
) : SaveToStorageStrategy {
    actual override fun giveStorageHandle(fileName: String, persistent: Boolean): StorageHandle {
        // filesDir is never purged by the system, unlike cacheDir.
        val dir = if (persistent) File(context.filesDir, "memecut").apply { mkdirs() } else context.cacheDir
        val file = File(dir, fileName)

        return object : StorageHandle {
            override val identifier: String?
                get() = file.absolutePath

            override suspend fun write(bytes: ByteArray) {
                withContext(Dispatchers.IO) {
                    file.writeBytes(bytes)
                }
            }

            override suspend fun delete() {
                withContext(Dispatchers.IO) { file.delete() }
            }

            override suspend fun read(): ByteArray? = withContext(Dispatchers.IO) {
                if (file.exists()) file.readBytes() else null
            }
        }
    }
}