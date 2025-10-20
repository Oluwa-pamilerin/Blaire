package com.libro.app.data.repository

import com.libro.app.data.api.VoiceBookApiService
import com.libro.app.data.model.Book
import com.libro.app.data.model.Episode
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceBookRepository @Inject constructor(
    private val apiService: VoiceBookApiService
) {
    suspend fun getAllBooksWithVoiceBook(): Result<List<Book>> {
        return try {
            val response = apiService.getAllBooksWithVoiceBook()
            if (response.isSuccessful) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception("Failed to fetch books: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getAllEpisodes(bookUuid: String): Result<List<Episode>> {
        // Deprecated: episodes are now embedded in the books payload
        return Result.success(emptyList())
    }
}
