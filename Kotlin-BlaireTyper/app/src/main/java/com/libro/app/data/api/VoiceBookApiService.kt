package com.libro.app.data.api

import com.libro.app.data.model.BooksResponse
import com.libro.app.data.model.EpisodesResponse
import com.libro.app.data.model.SearchResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface VoiceBookApiService {
    @GET("voiceBook/getAllBooksWithVoiceBook")
    suspend fun getAllBooksWithVoiceBook(): Response<BooksResponse>
    
    @GET("search")
    suspend fun searchBooks(@Query("q") query: String): Response<SearchResponse>
}
