package com.example.myquizapp.domain.usecases

import com.example.myquizapp.domain.model.QuestionUIModel
import com.example.myquizapp.domain.repository.QuestionRepository
import com.example.myquizapp.presenter.Result
import javax.inject.Inject

class GetQuestionsUseCase @Inject constructor(private val repository: QuestionRepository) {
    suspend operator fun invoke(): Result<List<QuestionUIModel>> = repository.fetchQuestions()
}