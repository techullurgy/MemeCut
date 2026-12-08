package com.techullurgy.memecut.data

import com.techullurgy.memecut.domain.SaveToStorageStrategy
import com.techullurgy.memecut.domain.StorageHandle
import org.koin.core.annotation.Singleton

@Singleton
actual class CacheStorageStrategy : SaveToStorageStrategy {
    actual override fun giveStorageHandle(fileName: String, persistent: Boolean): StorageHandle {
        TODO("Not yet implemented")
    }
}