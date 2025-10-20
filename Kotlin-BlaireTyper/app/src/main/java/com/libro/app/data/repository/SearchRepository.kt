package com.libro.app.data.repository

import android.util.Log
import com.libro.app.data.api.VoiceBookApiService
import com.libro.app.data.model.SearchBook
import com.libro.app.data.model.SearchResponse
import com.libro.app.ui.main.HomeBook
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepository @Inject constructor(
    private val apiService: VoiceBookApiService
) {
    companion object {
        private const val TAG = "SearchRepository"
    }
    
    suspend fun searchBooks(query: String): Result<List<HomeBook>> {
        Log.d(TAG, "Starting search for query: '$query'")
        return try {
            Log.d(TAG, "Making API call to search endpoint")
            val response = apiService.searchBooks(query)
            Log.d(TAG, "API response received - Success: ${response.isSuccessful}, Code: ${response.code()}")
            
            if (response.isSuccessful) {
                val searchResponse = response.body()
                if (searchResponse != null) {
                    Log.d(TAG, "Search response parsed successfully")
                    Log.d(TAG, "Total results: ${searchResponse.metadata.totalResults}")
                    Log.d(TAG, "Books found: ${searchResponse.metadata.resultCounts.books}")
                    Log.d(TAG, "Users found: ${searchResponse.metadata.resultCounts.users}")
                    Log.d(TAG, "Clubs found: ${searchResponse.metadata.resultCounts.clubs}")
                    Log.d(TAG, "Posts found: ${searchResponse.metadata.resultCounts.posts}")
                    
                    val homeBooks = searchResponse.data.books.map { searchBook ->
                        Log.v(TAG, "Converting book: ${searchBook.title}")
                        convertSearchBookToHomeBook(searchBook)
                    }
                    Log.d(TAG, "Successfully converted ${homeBooks.size} books to HomeBook objects")
                    Result.success(homeBooks)
                } else {
                    Log.w(TAG, "Search response body is null")
                    Result.failure(Exception("Empty response"))
                }
            } else {
                Log.e(TAG, "API call failed with code: ${response.code()}, message: ${response.message()}")
                Result.failure(Exception("API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during search: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    private fun convertSearchBookToHomeBook(searchBook: SearchBook): HomeBook {
        return HomeBook(
            bookUuid = searchBook.bookUuid,
            title = searchBook.title,
            coverImgFront = searchBook.coverImgFront,
            aboutBook = searchBook.aboutBook,
            authorFirstname = searchBook.publisherFirstname,
            authorLastname = searchBook.publisherLastname,
            rating = searchBook.rating,
            tags = searchBook.tags,
            hasVoicebook = searchBook.hasVoicebook,
            format = searchBook.format
        )
    }
}
