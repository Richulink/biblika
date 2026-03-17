package com.example.biblikalearn.ui.data

data class LearnItem(
    val id: Int,
    val title: String,
    val description: String,
    val imageRes: Int,
    val currentLevel: Int,
    val maxLevel: Int
)

