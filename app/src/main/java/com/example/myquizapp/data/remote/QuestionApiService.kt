package com.example.myquizapp.data.remote

import com.example.myquizapp.data.model.QuestionEntity
import retrofit2.Response
import retrofit2.http.GET

interface QuestionApiService {

    //https://gist.githubusercontent.com/dr-samrat/53846277a8fcb034e482906ccc0d12b2/raw

    @GET("dr-samrat/53846277a8fcb034e482906ccc0d12b2/raw")
    suspend fun getQuestions(): Response<List<QuestionEntity>>


}