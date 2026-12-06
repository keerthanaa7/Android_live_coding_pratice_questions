package com.example.practice1

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePostApiService(): PostApiService {
        return RetrofitInstance.postApiService
    }

    @Provides
    @Singleton
    fun providePostRepository(): PostRepository {
        return PostRepository()
    }
}
