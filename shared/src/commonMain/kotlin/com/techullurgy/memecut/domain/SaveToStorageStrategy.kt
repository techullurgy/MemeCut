package com.techullurgy.memecut.domain

interface SaveToStorageStrategy {
    /**
     * @param persistent true for app data that must survive the OS clearing caches
     * (drafts, imported photos); false for disposable cache files such as exports.
     */
    fun giveStorageHandle(fileName: String, persistent: Boolean = false): StorageHandle
}