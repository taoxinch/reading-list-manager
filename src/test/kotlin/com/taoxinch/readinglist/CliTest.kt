package com.taoxinch.readinglist

import com.github.ajalt.clikt.core.CliktError
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CliTest {

    @Test
    fun `add parses title author and options`() {
        val cmd = AddCommand()
        cmd.parse(listOf("Clean Code", "Robert Martin", "--rating", "5", "--status", "reading"))
        assertEquals("Clean Code", cmd.title)
        assertEquals("Robert Martin", cmd.author)
        assertEquals(5, cmd.rating)
        assertEquals("reading", cmd.status)
    }

    @Test
    fun `add rejects an unknown status value`() {
        val cmd = AddCommand()
        assertThrows<CliktError> { cmd.parse(listOf("T", "A", "--status", "bogus")) }
    }

    @Test
    fun `add requires title and author`() {
        val cmd = AddCommand()
        assertThrows<CliktError> { cmd.parse(listOf()) }
    }

    @Test
    fun `list parses the sort option`() {
        val cmd = ListCommand()
        cmd.parse(listOf("--sort", "author"))
        assertEquals("author", cmd.sort)
    }
}
