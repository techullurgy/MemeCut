package com.techullurgy.memecut.domain

interface StorageHandle {
    val identifier: String?
    suspend fun write(bytes: ByteArray)
}