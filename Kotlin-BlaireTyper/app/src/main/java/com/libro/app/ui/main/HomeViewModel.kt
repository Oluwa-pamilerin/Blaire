package com.libro.app.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libro.app.common.UiState
import com.libro.app.data.remote.ApiClient
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
  private val apiClient: ApiClient
) : ViewModel() {

  private val _continueReadingState = MutableStateFlow<UiState<List<HomeBook>>?>(null)
  val continueReadingState: StateFlow<UiState<List<HomeBook>>?> = _continueReadingState.asStateFlow()

  private val _suggestionsState = MutableStateFlow<UiState<List<HomeBook>>?>(null)
  val suggestionsState: StateFlow<UiState<List<HomeBook>>?> = _suggestionsState.asStateFlow()

  private val _trendingState = MutableStateFlow<UiState<List<HomeBook>>?>(null)
  val trendingState: StateFlow<UiState<List<HomeBook>>?> = _trendingState.asStateFlow()

  private val _genresState = MutableStateFlow<UiState<List<GenreGroup>>?>(null)
  val genresState: StateFlow<UiState<List<GenreGroup>>?> = _genresState.asStateFlow()

  private val _advertsState = MutableStateFlow<UiState<List<AdvertItem>>?>(null)
  val advertsState: StateFlow<UiState<List<AdvertItem>>?> = _advertsState.asStateFlow()

  fun loadAll() {
    if (_continueReadingState.value == null) _continueReadingState.value = UiState.Loading
    if (_suggestionsState.value == null) _suggestionsState.value = UiState.Loading
    if (_trendingState.value == null) _trendingState.value = UiState.Loading
    if (_genresState.value == null) _genresState.value = UiState.Loading
    if (_advertsState.value == null) _advertsState.value = UiState.Loading

    viewModelScope.launch {
      // 1. Continue Reading - Load first
      launch {
        runCatching { fetchContinueReading() }.fold(
          onSuccess = { _continueReadingState.value = UiState.Success(it) },
          onFailure = { _continueReadingState.value = UiState.Error(it.message ?: "Failed to load continue reading") }
        )
      }

      // 2. Genres - Load second
      launch {
        runCatching { fetchGenres() }.fold(
          onSuccess = { _genresState.value = UiState.Success(it) },
          onFailure = { _genresState.value = UiState.Error(it.message ?: "Failed to load genres") }
        )
      }

      // 3. Handpicked for you (Suggestions) - Load third
      launch {
        runCatching { fetchSuggestions() }.fold(
          onSuccess = { _suggestionsState.value = UiState.Success(it) },
          onFailure = { _suggestionsState.value = UiState.Error(it.message ?: "Failed to load suggestions") }
        )
      }

      // 4. Highlights (Adverts) - Load fourth
      launch {
        runCatching { fetchAdverts() }.fold(
          onSuccess = { _advertsState.value = UiState.Success(it) },
          onFailure = { _advertsState.value = UiState.Error(it.message ?: "Failed to load adverts") }
        )
      }

      // 5. Trending - Load last
      launch {
        runCatching { fetchTrending() }.fold(
          onSuccess = { _trendingState.value = UiState.Success(it) },
          onFailure = { _trendingState.value = UiState.Error(it.message ?: "Failed to load trending books") }
        )
      }
    }
  }

  private suspend fun fetchContinueReading(): List<HomeBook> {
    val json = apiClient.request(
      url = "http://54.229.28.74:4000/api/read/readingBooksForHome",
      method = "GET"
    )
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

  private suspend fun fetchSuggestions(): List<HomeBook> {
    val json = apiClient.request(
      url = "http://54.229.28.74:4000/api/bookSuggestions",
      method = "GET"
    )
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

  private suspend fun fetchTrending(): List<HomeBook> {
    val json = apiClient.request(
      url = "http://54.229.28.74:4000/api/book/trendingBooks",
      method = "GET"
    )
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

  private suspend fun fetchGenres(): List<GenreGroup> {
    val json = apiClient.request(
      url = "http://54.229.28.74:4000/api/genre/explore",
      method = "GET"
    )
    val moshi = com.squareup.moshi.Moshi.Builder()
      .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
      .build()
    val adapter = moshi.adapter(GenresResponse::class.java)
    val parsed = adapter.fromJson(json)
    val list = parsed?.data.orEmpty()
    return list.map { g ->
      GenreGroup(
        genre = g.genre ?: "",
        books = g.books.orEmpty().map { dto ->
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
      )
    }
  }

  private suspend fun fetchAdverts(): List<AdvertItem> {
    val result = mutableListOf<AdvertItem>()

    val moshi = com.squareup.moshi.Moshi.Builder()
      .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
      .build()

    val authorJson = apiClient.request(
      url = "http://54.229.28.74:4000/api/author/authorOfTheWeek",
      method = "GET"
    )
    val authorAdapter = moshi.adapter(AuthorOfWeekResponse::class.java)
    authorAdapter.fromJson(authorJson)?.data?.let { a ->
      result.add(
        AdvertItem(
          id = a.uuid ?: "",
          title = listOfNotNull(a.firstname, a.lastname).joinToString(" "),
          coverImage = a.cover_pic,
          profileImage = a.profile_pic,
          description = a.bio ?: "",
          type = "author",
          address = a.user_address
        )
      )
    }

    val bookOfWeekJson = apiClient.request(
      url = "http://54.229.28.74:4000/api/book/bookOfTheWeek",
      method = "GET"
    )
    val bookOfWeekAdapter = moshi.adapter(BookOfWeekResponse::class.java)
    val bookUuid = bookOfWeekAdapter.fromJson(bookOfWeekJson)?.data?.book_uuid
    if (!bookUuid.isNullOrBlank()) {
      val bookDetailJson = apiClient.request(
        url = "http://54.229.28.74:4000/api/book/?bookUuid=$bookUuid",
        method = "GET"
      )
      val bookDetailAdapter = moshi.adapter(BookDetailResponse::class.java)
      bookDetailAdapter.fromJson(bookDetailJson)?.data?.let { b ->
        result.add(
          AdvertItem(
            id = b.book_uuid ?: "",
            title = b.title ?: "",
            coverImage = b.cover_img_back,
            profileImage = b.cover_img_front,
            description = b.about_book ?: "",
            type = "book"
          )
        )
      }
    }

    val sponsoredJson = apiClient.request(
      url = "http://54.229.28.74:4000/api/bookSponsorship",
      method = "GET"
    )
    val sponsoredAdapter = moshi.adapter(SponsoredResponse::class.java)
    sponsoredAdapter.fromJson(sponsoredJson)?.data.orEmpty().forEach { s ->
      result.add(
        AdvertItem(
          id = s.uuid ?: "",
          title = s.title ?: "",
          coverImage = s.cover_img_back,
          profileImage = s.cover_img_front,
          description = s.about_book ?: "",
          type = "sponsored"
        )
      )
    }

    return result
  }
}

data class  HomeBook(
  val bookUuid: String?,
  val title: String,
  val coverImgFront: String?,
  val aboutBook: String?,
  val authorFirstname: String?,
  val authorLastname: String?,
  val rating: Double?,
  val tags: String?,
  val hasVoicebook: Boolean?,
  val format: String?
)

data class GenreGroup(
  val genre: String,
  val books: List<HomeBook>
)

data class AdvertItem(
  val id: String,
  val title: String,
  val coverImage: String?,
  val profileImage: String?,
  val description: String,
  val type: String,
  val address: String? = null
)

data class HomeBooksResponse(val data: List<HomeBookDto>?)
data class HomeBookDto(
  val book_uuid: String?,
  val title: String?,
  val cover_img_front: String?,
  val about_book: String?,
  val publisher_firstname: String?,
  val publisher_lastname: String?,
  val rating: Double?,
  val read_rate: Double?,
  val tags: String?,
  val has_voicebook: Boolean?,
  val format: String?
)

data class GenresResponse(val data: List<GenreDto>?)
data class GenreDto(
  val genre: String?,
  val books: List<HomeBookDto>?
)

private data class AuthorOfWeekResponse(val data: AuthorDto?)
private data class AuthorDto(
  val uuid: String?,
  val firstname: String?,
  val lastname: String?,
  val cover_pic: String?,
  val profile_pic: String?,
  val bio: String?,
  val user_address: String?
)

private data class BookOfWeekResponse(val data: BookOfWeekDto?)
private data class BookOfWeekDto(
  val book_uuid: String?
)

private data class BookDetailResponse(val data: BookDetailDto?)
private data class BookDetailDto(
  val book_uuid: String?,
  val title: String?,
  val cover_img_back: String?,
  val cover_img_front: String?,
  val about_book: String?
)

private data class SponsoredResponse(val data: List<SponsoredDto>?)
private data class SponsoredDto(
  val uuid: String?,
  val title: String?,
  val cover_img_back: String?,
  val cover_img_front: String?,
  val about_book: String?,
  val about_author: String?
)