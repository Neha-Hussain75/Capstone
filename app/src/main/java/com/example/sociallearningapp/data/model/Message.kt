package com.example.sociallearningapp.data.model

data class Message(
    val id: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val senderId: String = "",
    val senderName: String = ""
)
