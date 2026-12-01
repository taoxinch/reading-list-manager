package com.taoxinch.readinglist.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class BookTest {

    @Test
    fun `book defaults to want-to-read with no rating`() {
        val b = Book("Clean Code", "Robert Martin")
        assertEquals(ReadingStatus.WANT_TO_READ, b.status)
        assertEquals(null, b.rating)
    }

    @Test
    fun `blank title is rejected`() {
        assertThrows<IllegalArgumentException> { Book("   ", "Author") }
    }

    @Test
    fun `blank author is rejected`() {
        assertThrows<IllegalArgumentException> { Book("Title", "") }
    }

    @Test
    fun `rating outside 1 to 5 is rejected`() {
        assertThrows<IllegalArgumentException> { Book("T", "A", rating = 0) }
        assertThrows<IllegalArgumentException> { Book("T", "A", rating = 6) }
    }

    @Test
    fun `rating between 1 and 5 is accepted`() {
        assertEquals(1, Book("T", "A", rating = 1).rating)
        assertEquals(5, Book("T", "A", rating = 5).rating)
    }
}
