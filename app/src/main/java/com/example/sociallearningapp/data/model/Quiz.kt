package com.example.sociallearningapp.data.model

data class QuizQuestion(
    val id: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val imageRes: Int? = null
)

data class Quiz(
    val id: String = "",
    val title: String = "",
    val questions: List<QuizQuestion> = emptyList()
)
