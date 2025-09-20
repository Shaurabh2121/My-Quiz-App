package com.example.myquizapp.data.repository

import com.example.myquizapp.data.mapper.toUIModelList
import com.example.myquizapp.presenter.Result
import com.example.myquizapp.data.remote.QuestionApiService
import com.example.myquizapp.domain.model.QuestionUIModel
import com.example.myquizapp.domain.repository.QuestionRepository
import javax.inject.Inject

class QuestionRepositoryImpl @Inject constructor(private val apiService: QuestionApiService) :
    QuestionRepository {
    override suspend fun fetchQuestions(): Result<List<QuestionUIModel>> {
        return try {
            val response = apiService.getQuestions()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.Success(body.toUIModelList())
                } else {
                    Result.Error("Empty response body")
                }
            } else {
                Result.Error("API error: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Network failure: ${e.localizedMessage}", e)
        }
    }
}