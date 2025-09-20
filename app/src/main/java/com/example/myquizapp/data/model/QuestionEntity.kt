package com.example.myquizapp.data.model

data class QuestionEntity(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int
)
