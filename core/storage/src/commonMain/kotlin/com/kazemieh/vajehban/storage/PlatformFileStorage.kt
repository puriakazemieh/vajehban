package com.kazemieh.vajehban.storage

import org.koin.dsl.module

interface PlatformFileStorage {
    suspend fun writeText(fileName: String, content: String): Boolean
    suspend fun readText(fileName: String): String?
    suspend fun listFiles(): List<String>
    suspend fun deleteFile(fileName: String): Boolean
}

class InMemoryFileStorage : PlatformFileStorage {
    private val store = mutableMapOf<String, String>()
    override suspend fun writeText(fileName: String, content: String): Boolean {
        store[fileName] = content
        return true
    }

    override suspend fun readText(fileName: String): String? = store[fileName]
    override suspend fun listFiles(): List<String> = store.keys.sorted()
    override suspend fun deleteFile(fileName: String): Boolean = store.remove(fileName) != null
}

val storageModule = module {
    single<PlatformFileStorage> { InMemoryFileStorage() }
}
