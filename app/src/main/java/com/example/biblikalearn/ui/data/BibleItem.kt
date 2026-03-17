package com.example.biblikalearn.ui.data

sealed class BibleItem {
    data class Chapter(val number: Int) : BibleItem()
    data class Verse(
        val bookNumber: Int,
        val chapter: Int,
        val number: Int,
        val text: String
    ) : BibleItem()
}

