package com.techullurgy.memecut.domain

import kotlin.uuid.Uuid

interface MemeExporter {
    suspend fun exportMeme(
        memeBytes: ByteArray,
        fileName: String = "meme_${Uuid.random()}.jpg"
    ): Result<String>
}