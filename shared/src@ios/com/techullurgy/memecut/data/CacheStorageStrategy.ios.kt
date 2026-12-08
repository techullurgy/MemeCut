package com.techullurgy.memecut.data

import com.techullurgy.memecut.domain.SaveToStorageStrategy
import com.techullurgy.memecut.domain.StorageHandle
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Singleton
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSData
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.Foundation.dataWithBytes
import platform.Foundation.dataWithContentsOfFile
import platform.posix.memcpy
import platform.Foundation.writeToFile

@OptIn(ExperimentalForeignApi::class)
@Singleton
actual class CacheStorageStrategy : SaveToStorageStrategy {
    actual override fun giveStorageHandle(fileName: String, persistent: Boolean): StorageHandle {
        // The Documents directory is not purged by iOS, unlike Caches.
        val cacheDirectory = NSSearchPathForDirectoriesInDomains(
            if (persistent) NSDocumentDirectory else NSCachesDirectory,
            NSUserDomainMask,
            true
        ).firstOrNull() as? String ?: throw IllegalStateException("Could not find cache directory")

        return object : StorageHandle {
            override val identifier: String
                get() = "$cacheDirectory/$fileName"

            override suspend fun write(bytes: ByteArray) {
                withContext(Dispatchers.IO) {
                    bytes.usePinned {
                        NSData.dataWithBytes(
                            it.addressOf(0),
                            bytes.size.toULong()
                        ).writeToFile(identifier, true)
                    }
                }
            }

            override suspend fun delete() {
                withContext(Dispatchers.IO) {
                    NSFileManager.defaultManager.removeItemAtPath(identifier, null)
                }
            }

            override suspend fun read(): ByteArray? = withContext(Dispatchers.IO) {
                NSData.dataWithContentsOfFile(identifier)?.toByteArray()
            }
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray = ByteArray(length.toInt()).also { out ->
    if (out.isNotEmpty()) out.usePinned { memcpy(it.addressOf(0), bytes, length) }
}