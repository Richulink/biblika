package com.example.biblikalearn.ui.study.data

data class Task(
    val id: Int,
    val studyId: Int,
    val title: String,
    val createdAt: Long,
    val completed: Boolean
)