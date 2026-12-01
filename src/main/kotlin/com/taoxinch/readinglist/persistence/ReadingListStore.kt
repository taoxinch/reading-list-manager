package com.taoxinch.readinglist.persistence

import com.taoxinch.readinglist.domain.ReadingList
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

/**
 * Persists a [ReadingList] as pretty-printed JSON at [file].
 * Missing files load as an empty list; unreadable or corrupt files fail with a clear message.
 */
class ReadingListStore(private val file: Path) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun load(): ReadingList {
        if (!Files.exists(file)) return ReadingList()
        return try {
            json.decodeFromString<ReadingList>(Files.readString(file))
        } catch (e: IOException) {
            throw IllegalStateException("cannot read data file '$file': ${e.message}", e)
        } catch (e: SerializationException) {
            throw IllegalStateException("cannot parse data file '$file': ${e.message}", e)
        }
    }

    fun save(list: ReadingList) {
        try {
            file.parent?.let { Files.createDirectories(it) }
            Files.writeString(file, json.encodeToString(list))
        } catch (e: IOException) {
            throw IllegalStateException("cannot write data file '$file': ${e.message}", e)
        } catch (e: SerializationException) {
            throw IllegalStateException("cannot serialize reading list: ${e.message}", e)
        }
    }
}
