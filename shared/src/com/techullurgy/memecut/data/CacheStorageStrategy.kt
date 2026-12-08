package com.techullurgy.memecut.data

import com.techullurgy.memecut.domain.SaveToStorageStrategy
import com.techullurgy.memecut.domain.StorageHandle

expect class CacheStorageStrategy: SaveToStorageStrategy {
    override fun giveStorageHandle(fileName: String, persistent: Boolean): StorageHandle
}