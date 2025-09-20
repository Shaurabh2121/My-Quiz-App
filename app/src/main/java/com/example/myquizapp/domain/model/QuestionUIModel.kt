package com.example.myquizapp.domain.model

data class QuestionUIModel(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int
)
