package com.taoxinch.readinglist

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.CliktError
import com.github.ajalt.clikt.core.subcommands
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.choice
import com.github.ajalt.clikt.parameters.types.int
import com.taoxinch.readinglist.domain.Book
import com.taoxinch.readinglist.domain.BookNotFoundException
import com.taoxinch.readinglist.domain.DuplicateBookException
import com.taoxinch.readinglist.domain.ReadingList
import com.taoxinch.readinglist.domain.ReadingStatus
import com.taoxinch.readinglist.persistence.ReadingListStore
import java.nio.file.Paths

private const val DEFAULT_FILE = "readinglist.json"

private fun parseStatus(s: String): ReadingStatus = when (s.lowercase()) {
    "want-to-read", "want", "todo" -> ReadingStatus.WANT_TO_READ
    "reading", "in-progress" -> ReadingStatus.READING
    "finished", "read", "done" -> ReadingStatus.FINISHED
    else -> throw IllegalArgumentException("unknown status '$s'")
}

private fun formatBook(b: Book): String {
    val rating = b.rating?.let { " [${it}/5]" } ?: ""
    val note = if (b.note.isNotBlank()) " | ${b.note}" else ""
    return "${b.title} - ${b.author} (${b.status.label})$rating$note"
}

/**
 * Base command: every sub-command loads the list from the JSON file, mutates or reads it,
 * then persists it back. Domain exceptions are translated into user-facing CLI errors.
 */
abstract class ReadingListCommand(name: String, help: String) : CliktCommand(name = name, help = help) {
    internal val file by option("--file", "-f", help = "JSON data file path").default(DEFAULT_FILE)

    final override fun run() {
        val store = ReadingListStore(Paths.get(file))
        try {
            val list = store.load()
            execute(list, store)
            store.save(list)
        } catch (e: DuplicateBookException) {
            throw CliktError(e.message ?: "book already exists", e)
        } catch (e: BookNotFoundException) {
            throw CliktError(e.message ?: "book not found", e)
        } catch (e: IllegalArgumentException) {
            throw CliktError(e.message ?: "invalid input", e)
        } catch (e: IllegalStateException) {
            throw CliktError(e.message ?: "data error", e)
        }
    }

    internal abstract fun execute(list: ReadingList, store: ReadingListStore)
}

class AddCommand : ReadingListCommand(name = "add", help = "Add a book to the reading list") {
    internal val title by argument("title", help = "Book title")
    internal val author by argument("author", help = "Book author")
    internal val status by option("--status", "-s", help = "Reading status")
        .choice("want-to-read", "reading", "finished").default("want-to-read")
    internal val rating by option("--rating", "-r", help = "Rating 1-5").int()
    internal val note by option("--note", "-n", help = "Personal note").default("")

    internal override fun execute(list: ReadingList, store: ReadingListStore) {
        val book = Book(title.trim(), author.trim(), parseStatus(status), rating, note.trim())
        list.add(book)
        echo("Added: ${formatBook(book)}")
    }
}

class ListCommand : ReadingListCommand(name = "list", help = "List books in the reading list") {
    internal val status by option("--status", "-s", help = "Filter by status")
        .choice("want-to-read", "reading", "finished")
    internal val sort by option("--sort", help = "Sort by title or author")
        .choice("title", "author").default("title")

    internal override fun execute(list: ReadingList, store: ReadingListStore) {
        val books = status?.let { list.filterByStatus(parseStatus(it)) } ?: list.books.toList()
        val sorted = if (sort == "author") books.sortedBy { it.author.lowercase() }
                     else books.sortedBy { it.title.lowercase() }
        if (sorted.isEmpty()) {
            echo("(no books)")
        } else {
            sorted.forEach { echo(formatBook(it)) }
        }
    }
}

class UpdateCommand : ReadingListCommand(name = "update", help = "Update a book's status, rating or note") {
    internal val title by argument("title", help = "Book title")
    internal val status by option("--status", "-s", help = "New status")
        .choice("want-to-read", "reading", "finished")
    internal val rating by option("--rating", "-r", help = "New rating 1-5").int()
    internal val note by option("--note", "-n", help = "New note")

    internal override fun execute(list: ReadingList, store: ReadingListStore) {
        require(status != null || rating != null || note != null) {
            "provide at least one of --status, --rating, --note"
        }
        val updated = list.update(title.trim(), status?.let { parseStatus(it) }, rating, note?.trim())
        echo("Updated: ${formatBook(updated)}")
    }
}

class RemoveCommand : ReadingListCommand(name = "remove", help = "Remove a book from the reading list") {
    internal val title by argument("title", help = "Book title")

    internal override fun execute(list: ReadingList, store: ReadingListStore) {
        val removed = list.remove(title.trim())
        echo("Removed: ${removed.title} by ${removed.author}")
    }
}

class StatsCommand : ReadingListCommand(name = "stats", help = "Show reading statistics") {
    internal override fun execute(list: ReadingList, store: ReadingListStore) {
        val counts = list.countByStatus()
        echo("Total books: ${list.books.size}")
        ReadingStatus.entries.forEach { s -> echo("  ${s.label}: ${counts[s] ?: 0}") }
    }
}

class ReadingListApp : CliktCommand(name = "reading-list", help = "Manage a personal reading list") {
    override fun run() = Unit
}

fun main(args: Array<String>) =
    ReadingListApp()
        .subcommands(AddCommand(), ListCommand(), UpdateCommand(), RemoveCommand(), StatsCommand())
        .main(args)
