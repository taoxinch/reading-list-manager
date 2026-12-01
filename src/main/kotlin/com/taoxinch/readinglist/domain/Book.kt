package com.taoxinch.readinglist.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ReadingStatus(val label: String) {
    @SerialName("want-to-read") WANT_TO_READ("want to read"),
    @SerialName("reading") READING("reading"),
    @SerialName("finished") FINISHED("finished")
}

@Serializable
data class Book(
    val title: String,
    val author: String,
    val status: ReadingStatus = ReadingStatus.WANT_TO_READ,
    val rating: Int? = null,
    val note: String = ""
) {
    init {
        require(title.isNotBlank()) { "title must not be blank" }
        require(author.isNotBlank()) { "author must not be blank" }
        require(rating == null || rating in MIN_RATING..MAX_RATING) {
            "rating must be between $MIN_RATING and $MAX_RATING"
        }
    }

    companion object {
        const val MIN_RATING = 1
        const val MAX_RATING = 5
    }
}
