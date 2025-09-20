package com.example.myquizapp.domain.repository

import com.example.myquizapp.domain.model.QuestionUIModel
import com.example.myquizapp.presenter.Result


interface QuestionRepository {
    suspend fun fetchQuestions(): Result<List<QuestionUIModel>>
}