package com.example.sociallearningapp.data.model

data class QuizResult(
    val id: String = "",
    val quizId: String = "",
    val score: Int = 0,
    val total: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    // optional: store chosen answers as indices per question
    val chosenAnswers: List<Int> = emptyList()
)
