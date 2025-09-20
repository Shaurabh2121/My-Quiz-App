package com.example.myquizapp.data.mapper

import com.example.myquizapp.data.model.QuestionEntity
import com.example.myquizapp.domain.model.QuestionUIModel

fun List<QuestionEntity>.toUIModelList(): List<QuestionUIModel> {
    return this.map { entity ->
        QuestionUIModel(
            id = entity.id,
            question = entity.question,
            options = entity.options,
            correctOptionIndex = entity.correctOptionIndex
        )
    }
}