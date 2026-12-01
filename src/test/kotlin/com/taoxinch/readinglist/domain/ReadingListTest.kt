package com.taoxinch.readinglist.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ReadingListTest {

    private fun book(title: String, status: ReadingStatus = ReadingStatus.WANT_TO_READ) =
        Book(title, "Author", status)

    @Test
    fun `add stores a book and rejects duplicates case-insensitively`() {
        val list = ReadingList()
        list.add(book("Clean Code"))
        assertEquals(1, list.books.size)
        assertThrows<DuplicateBookException> { list.add(book("clean code")) }
    }

    @Test
    fun `remove deletes by title case-insensitively`() {
        val list = ReadingList()
        list.add(book("Clean Code"))
        val removed = list.remove("CLEAN CODE")
        assertEquals("Clean Code", removed.title)
        assertTrue(list.books.isEmpty())
    }

    @Test
    fun `remove of a missing book throws`() {
        val list = ReadingList()
        assertThrows<BookNotFoundException> { list.remove("nope") }
    }

    @Test
    fun `update changes status rating and note`() {
        val list = ReadingList()
        list.add(book("Clean Code"))
        val updated = list.update("Clean Code", status = ReadingStatus.FINISHED, rating = 5, note = "great")
        assertEquals(ReadingStatus.FINISHED, updated.status)
        assertEquals(5, updated.rating)
        assertEquals("great", updated.note)
    }

    @Test
    fun `update of a missing book throws`() {
        val list = ReadingList()
        assertThrows<BookNotFoundException> { list.update("nope", status = ReadingStatus.READING) }
    }

    @Test
    fun `filterByStatus returns only matching books`() {
        val list = ReadingList()
        list.add(book("A", ReadingStatus.READING))
        list.add(book("B", ReadingStatus.FINISHED))
        list.add(book("C", ReadingStatus.READING))
        assertEquals(listOf("A", "C"), list.filterByStatus(ReadingStatus.READING).map { it.title })
    }

    @Test
    fun `sortedByTitle sorts case-insensitively`() {
        val list = ReadingList()
        list.add(book("banana"))
        list.add(book("Apple"))
        assertEquals(listOf("Apple", "banana"), list.sortedByTitle().map { it.title })
    }

    @Test
    fun `countByStatus tallies each status`() {
        val list = ReadingList()
        list.add(book("A", ReadingStatus.READING))
        list.add(book("B", ReadingStatus.READING))
        list.add(book("C", ReadingStatus.FINISHED))
        val counts = list.countByStatus()
        assertEquals(2, counts[ReadingStatus.READING])
        assertEquals(1, counts[ReadingStatus.FINISHED])
        assertEquals(0, counts[ReadingStatus.WANT_TO_READ] ?: 0)
    }
}
