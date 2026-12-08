package com.techullurgy.memecut.domain

interface StorageHandle {
    val identifier: String?
    suspend fun write(bytes: ByteArray)

    /** Returns the stored bytes, or null if nothing has been written yet. */
    suspend fun read(): ByteArray?

    suspend fun delete()
}
