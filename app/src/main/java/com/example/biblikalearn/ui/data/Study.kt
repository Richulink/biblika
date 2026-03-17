package com.example.biblikalearn.ui.data

data class Study(
    val id: Int,
    val title: String,
    val description: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val tags: String?
)