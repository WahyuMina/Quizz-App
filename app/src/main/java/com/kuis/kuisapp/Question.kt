package com.kuis.kuisapp

/**
 * Data class untuk merepresentasikan satu pertanyaan kuis.
 */
data class Question(
    val text: String,
    val options: List<String>,
    val correctAnswer: Int,
    val keyword: String? = null,
    val imageResId: Int? = null
)
