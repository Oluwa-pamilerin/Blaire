package com.libro.app.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libro.app.data.remote.ApiClient
import com.libro.app.data.model.Episode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VoiceBookViewModel @Inject constructor(
    private val apiClient: ApiClient
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(VoiceBookUiState())
    val uiState: StateFlow<VoiceBookUiState> = _uiState.asStateFlow()
    
    fun loadBooks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            runCatching {
                // Fetch the same sources used on Home and aggregate
                val continueDeferred = async { fetchHomeList("http://54.229.28.74:4000/api/read/readingBooksForHome") }
                val suggestionsDeferred = async { fetchHomeList("http://54.229.28.74:4000/api/bookSuggestions") }
                val trendingDeferred = async { fetchHomeList("http://54.229.28.74:4000/api/book/trendingBooks") }
                val genresDeferred = async { fetchGenresFlatten() }

                val aggregated = buildList {
                    addAll(continueDeferred.await())
                    addAll(suggestionsDeferred.await())
                    addAll(trendingDeferred.await())
                    addAll(genresDeferred.await())
                }
                    .filter { it.hasVoicebook == true }
                    .distinctBy { it.bookUuid }

                aggregated
            }.onSuccess { list ->
                android.util.Log.d("VoiceBookVM", "Aggregated voicebooks: ${list.size}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                    books = list,
                        error = null
                    )
            }.onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Unknown error occurred"
                    )
                }
        }
    }
    
    private suspend fun fetchHomeList(url: String): List<HomeBook> {
        val json = apiClient.request(url = url, method = "GET")
        val moshi = com.squareup.moshi.Moshi.Builder()
            .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
            .build()
        val adapter = moshi.adapter(HomeBooksResponse::class.java)
        val parsed = adapter.fromJson(json)
        val list = parsed?.data.orEmpty()
        return list.map { dto ->
            HomeBook(
                bookUuid = dto.book_uuid,
                title = dto.title ?: "Untitled",
                coverImgFront = dto.cover_img_front,
                aboutBook = dto.about_book,
                authorFirstname = dto.publisher_firstname,
                authorLastname = dto.publisher_lastname,
                rating = dto.rating ?: dto.read_rate,
                tags = dto.tags,
                hasVoicebook = dto.has_voicebook,
                format = dto.format
            )
        }
    }

    private suspend fun fetchGenresFlatten(): List<HomeBook> {
        val json = apiClient.request(url = "http://54.229.28.74:4000/api/genre/explore", method = "GET")
        val moshi = com.squareup.moshi.Moshi.Builder()
            .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
            .build()
        val adapter = moshi.adapter(GenresResponse::class.java)
        val parsed = adapter.fromJson(json)
        val groups = parsed?.data.orEmpty()
        return groups.flatMap { g ->
            g.books.orEmpty().map { dto ->
                HomeBook(
                    bookUuid = dto.book_uuid,
                    title = dto.title ?: "Untitled",
                    coverImgFront = dto.cover_img_front,
                    aboutBook = dto.about_book,
                    authorFirstname = dto.publisher_firstname,
                    authorLastname = dto.publisher_lastname,
                    rating = dto.rating ?: dto.read_rate,
                    tags = dto.tags,
                    hasVoicebook = dto.has_voicebook,
                    format = dto.format
                )
            }
        }
    }

    fun loadEpisodes(bookUuid: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoadingEpisodes = true,
                episodesError = null,
                selectedBookUuid = bookUuid
            )
            runCatching {
                fetchEpisodes(bookUuid)
            }.onSuccess { list ->
                _uiState.value = _uiState.value.copy(
                    isLoadingEpisodes = false,
                    episodes = list,
                    episodesError = null
                )
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isLoadingEpisodes = false,
                    episodes = emptyList(),
                    episodesError = e.message ?: "Failed to load episodes"
                )
            }
        }
    }

    // Compatibility shims for EpisodePlayerScreen
	fun selectBook(book: HomeBook) {
        _uiState.value = _uiState.value.copy(
            selectedBook = book,
			selectedBookUuid = book.bookUuid,
			episodes = emptyList(),
			isLoadingEpisodes = false,
			episodesError = null
        )
		book.bookUuid?.let { loadEpisodes(it) }
    }

    fun selectBookByUuid(bookUuid: String) {
        val book = _uiState.value.books.firstOrNull { it.bookUuid == bookUuid }
        if (book != null) {
            selectBook(book)
        } else {
            _uiState.value = _uiState.value.copy(
                selectedBook = null,
                selectedBookUuid = null,
                episodes = emptyList()
            )
        }
    }

    fun selectEpisode(episode: Episode) {
        _uiState.value = _uiState.value.copy(selectedEpisode = episode)
    }

    fun deselectEpisode() {
        _uiState.value = _uiState.value.copy(selectedEpisode = null)
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(
            selectedBook = null,
            selectedEpisode = null,
            episodes = emptyList(),
            selectedBookUuid = null
        )
    }

    private suspend fun fetchEpisodes(bookUuid: String): List<Episode> {
        val url = "http://54.229.28.74:4000/api/voiceBook/allEpisodes?bookUuid=$bookUuid"
        val json = apiClient.request(url = url, method = "GET")
        val moshi = com.squareup.moshi.Moshi.Builder()
            .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
            .build()
        val adapter = moshi.adapter(com.libro.app.data.model.EpisodesResponse::class.java)
        val parsed = adapter.fromJson(json)
        return parsed?.data.orEmpty()
    }
}

data class VoiceBookUiState(
    val isLoading: Boolean = false,
    val isLoadingEpisodes: Boolean = false,
    val books: List<HomeBook> = emptyList(),
    val episodes: List<Episode> = emptyList(),
    val selectedBook: HomeBook? = null,
    val selectedEpisode: Episode? = null,
    val selectedBookUuid: String? = null,
    val error: String? = null,
    val episodesError: String? = null
)


