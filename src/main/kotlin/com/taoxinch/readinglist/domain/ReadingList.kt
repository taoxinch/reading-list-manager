package com.taoxinch.readinglist.domain

import kotlinx.serialization.Serializable

class DuplicateBookException(title: String) : Exception("book \"$title\" already exists")
class BookNotFoundException(title: String) : Exception("book \"$title\" not found")

/**
 * An ordered collection of books with the domain operations of a reading list:
 * add (with duplicate detection), remove, lookup, update, filter, sort and count-by-status.
 */
@Serializable
data class ReadingList(
    val books: MutableList<Book> = mutableListOf()
) {
    fun add(book: Book): Book {
        if (find(book.title) != null) throw DuplicateBookException(book.title)
        books.add(book)
        return book
    }

    fun remove(title: String): Book {
        val book = find(title) ?: throw BookNotFoundException(title)
        books.remove(book)
        return book
    }

    fun find(title: String): Book? =
        books.firstOrNull { it.title.equals(title, ignoreCase = true) }

    fun update(
        title: String,
        status: ReadingStatus? = null,
        rating: Int? = null,
        note: String? = null
    ): Book {
        val index = books.indexOfFirst { it.title.equals(title, ignoreCase = true) }
        if (index < 0) throw BookNotFoundException(title)
        val old = books[index]
        val updated = Book(
            title = old.title,
            author = old.author,
            status = status ?: old.status,
            rating = rating ?: old.rating,
            note = note ?: old.note
        )
        books[index] = updated
        return updated
    }

    fun filterByStatus(status: ReadingStatus): List<Book> = books.filter { it.status == status }

    fun sortedByTitle(): List<Book> = books.sortedBy { it.title.lowercase() }

    fun sortedByAuthor(): List<Book> = books.sortedBy { it.author.lowercase() }

    fun countByStatus(): Map<ReadingStatus, Int> = books.groupingBy { it.status }.eachCount()
}
