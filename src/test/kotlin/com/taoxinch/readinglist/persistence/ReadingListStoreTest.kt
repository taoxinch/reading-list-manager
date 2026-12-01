package com.taoxinch.readinglist.persistence

import com.taoxinch.readinglist.domain.Book
import com.taoxinch.readinglist.domain.ReadingList
import com.taoxinch.readinglist.domain.ReadingStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class ReadingListStoreTest {

    @TempDir
    lateinit var dir: Path

    @Test
    fun `round-trips a reading list to JSON and back`() {
        val file = dir.resolve("books.json")
        val store = ReadingListStore(file)
        val list = ReadingList(mutableListOf(Book("A", "X", ReadingStatus.FINISHED, 4, "note")))
        store.save(list)

        val loaded = store.load()
        assertEquals(1, loaded.books.size)
        assertEquals("A", loaded.books[0].title)
        assertEquals(ReadingStatus.FINISHED, loaded.books[0].status)
        assertEquals(4, loaded.books[0].rating)
        assertEquals("note", loaded.books[0].note)
    }

    @Test
    fun `a missing file loads as an empty list`() {
        val store = ReadingListStore(dir.resolve("does-not-exist.json"))
        assertTrue(store.load().books.isEmpty())
    }

    @Test
    fun `a corrupt file throws a clear error`() {
        val file = dir.resolve("corrupt.json")
        Files.writeString(file, "this is not json")
        assertThrows<IllegalStateException> { ReadingListStore(file).load() }
    }
}
