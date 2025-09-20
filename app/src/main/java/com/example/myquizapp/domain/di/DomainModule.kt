package com.example.myquizapp.domain.di

import com.example.myquizapp.data.remote.QuestionApiService
import com.example.myquizapp.data.repository.QuestionRepositoryImpl
import com.example.myquizapp.domain.repository.QuestionRepository
import com.example.myquizapp.domain.usecases.GetQuestionsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {

    @Provides
    fun provideSearchRepo(apiService: QuestionApiService): QuestionRepository {
        return QuestionRepositoryImpl(apiService)
    }

    @Provides
    fun provideGetQuestionsUseCase(repository: QuestionRepository): GetQuestionsUseCase {
        return GetQuestionsUseCase(repository)
    }

}