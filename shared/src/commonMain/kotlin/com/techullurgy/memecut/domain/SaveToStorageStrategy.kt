package com.techullurgy.memecut.domain

interface SaveToStorageStrategy {
    fun giveStorageHandle(fileName: String): StorageHandle
}