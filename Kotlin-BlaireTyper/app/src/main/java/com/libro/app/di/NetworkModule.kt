package com.libro.app.di

import com.libro.app.data.SimpleAuthService
import com.libro.app.data.api.VoiceBookApiService
import com.libro.app.data.remote.ApiClient
import com.libro.app.data.remote.AuthService
import com.libro.app.data.repository.SearchRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    @Provides
    @Singleton
    fun provideAuthService(apiClient: ApiClient): AuthService {
        return apiClient.retrofit.create(AuthService::class.java)
    }
    
    @Provides
    @Singleton
    fun provideSimpleAuthService(
        authService: AuthService,
    tokenManager: com.libro.app.data.local.TokenManager
    ): SimpleAuthService {
        return SimpleAuthService(authService, tokenManager)
    }
    
    @Provides
    @Singleton
    fun provideVoiceBookApiService(apiClient: ApiClient): VoiceBookApiService {
        return apiClient.retrofit.create(VoiceBookApiService::class.java)
    }
    
    @Provides
    @Singleton
    fun provideSearchRepository(apiService: VoiceBookApiService): SearchRepository {
        return SearchRepository(apiService)
    }
}
