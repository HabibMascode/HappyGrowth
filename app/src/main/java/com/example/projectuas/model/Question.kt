package com.example.projectuas.model

data class Question(
    val id: Int = 0,
    val questionText: String = "",
    val imageUrl: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val levelId: String = ""
)