package com.taoxinch.readinglist

import com.github.ajalt.clikt.core.CliktError
import com.taoxinch.readinglist.domain.Book
import com.taoxinch.readinglist.domain.ReadingList
import com.taoxinch.readinglist.domain.ReadingStatus
import com.taoxinch.readinglist.persistence.ReadingListStore
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class CliTest {

    @TempDir
    lateinit var dir: Path

    @Test
    fun `add command parses arguments and persists the book`() {
        val file = dir.resolve("books.json")
        AddCommand().parse(
            listOf("--file", file.toString(), "Clean Code", "Robert Martin", "--rating", "5", "--status", "reading")
        )
        val loaded = ReadingListStore(file).load()
        assertEquals(1, loaded.books.size)
        assertEquals("Clean Code", loaded.books[0].title)
        assertEquals(ReadingStatus.READING, loaded.books[0].status)
        assertEquals(5, loaded.books[0].rating)
    }

    @Test
    fun `add rejects an unknown status value`() {
        assertThrows<CliktError> { AddCommand().parse(listOf("T", "A", "--status", "bogus")) }
    }

    @Test
    fun `add requires title and author`() {
        assertThrows<CliktError> { AddCommand().parse(listOf()) }
    }

    @Test
    fun `remove command deletes a book`() {
        val file = dir.resolve("books.json")
        ReadingListStore(file).save(ReadingList(mutableListOf(Book("Clean Code", "Author"))))
        RemoveCommand().parse(listOf("--file", file.toString(), "Clean Code"))
        assertTrue(ReadingListStore(file).load().books.isEmpty())
    }

    @Test
    fun `update command changes the status`() {
        val file = dir.resolve("books.json")
        ReadingListStore(file).save(ReadingList(mutableListOf(Book("Clean Code", "Author"))))
        UpdateCommand().parse(listOf("--file", file.toString(), "Clean Code", "--status", "finished"))
        assertEquals(ReadingStatus.FINISHED, ReadingListStore(file).load().books[0].status)
    }

    @Test
    fun `stats command runs without error`() {
        val file = dir.resolve("books.json")
        ReadingListStore(file).save(ReadingList(mutableListOf(Book("A", "X"))))
        assertDoesNotThrow { StatsCommand().parse(listOf("--file", file.toString())) }
    }

    @Test
    fun `list command runs with a status filter`() {
        val file = dir.resolve("books.json")
        ReadingListStore(file).save(
            ReadingList(
                mutableListOf(
                    Book("A", "X", ReadingStatus.READING),
                    Book("B", "X", ReadingStatus.FINISHED),
                )
            )
        )
        assertDoesNotThrow { ListCommand().parse(listOf("--file", file.toString(), "--status", "reading")) }
    }
}
