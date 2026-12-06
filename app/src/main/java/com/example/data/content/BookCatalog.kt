package com.example.data.content

import com.example.model.Chapter

object BookCatalog {
    const val TOTAL_CHAPTERS: Int = 8

    val chapters: List<Chapter> by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        bookChaptersPartOne + bookChaptersPartTwo
    }

    fun getChapter(id: Int): Chapter =
        chapters.firstOrNull { it.id == id } ?: chapters.first()
}
