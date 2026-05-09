package com.example.biblikalearn.ui.data

data class Study(
    val id: Int,
    val title: String,
    val description: String?,
    val tags: String?,
    val createdAt: Long,
    val updatedAt: Long,

    val imageCover: Int = 0,
    val fontIndex: Int = 0,
    val fontSize: String = "medium"
)