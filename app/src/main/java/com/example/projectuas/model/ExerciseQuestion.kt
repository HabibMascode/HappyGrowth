package com.example.projectuas.model

data class ExerciseQuestion(
    val id: String = "",
    val categoryId: String = "",
    val correctAnswer: String = "",
    val imageUrl: String = "",
    val levelId: String = "",
    val options: List<String> = emptyList(),
    val order: Int = 0,
    val questionText: String = "",
    val questionType: String = ""
)
