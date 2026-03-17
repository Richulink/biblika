package com.example.biblikalearn.ui.data

import java.io.Serializable

data class ExamQuestion(
    val level: Int,   // volvemos a incluir este campo
    val intro: String,
    val question: String,
    val options: List<String>,
    val correctAnswer: String,
    val conclusion: String
) : Serializable
