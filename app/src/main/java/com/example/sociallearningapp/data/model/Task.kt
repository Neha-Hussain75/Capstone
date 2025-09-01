package com.example.sociallearningapp.data.model

data class Task(
    var id: String? = null,
    val title: String = "",
    val description: String = "",
    val date: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val status: TaskStatus = TaskStatus.PENDING,
    val userId: String = ""
)


