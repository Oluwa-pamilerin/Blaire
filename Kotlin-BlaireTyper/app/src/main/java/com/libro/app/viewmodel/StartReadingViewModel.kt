package com.libro.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libro.app.common.UiState
import com.libro.app.data.remote.ApiClient
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StartReadingViewModel @Inject constructor(
  private val apiClient: ApiClient
) : ViewModel() {

  private val _state = MutableStateFlow<UiState<StartReadingResponse>?>(null)
  val state: StateFlow<UiState<StartReadingResponse>?> = _state.asStateFlow()

  fun start(bookUuid: String, location: String = "home") {
    _state.value = UiState.Loading
    viewModelScope.launch {
      try {
        val url = "http://54.229.28.74:4000/api/read/start?bookUuid=${bookUuid}&location=${location}"
        val json = apiClient.request(url = url, method = "GET")

        val moshi = Moshi.Builder()
          .add(KotlinJsonAdapterFactory())
          .build()
        val adapter = moshi.adapter(StartReadingResponse::class.java)
        val parsed = adapter.fromJson(json)
        if (parsed == null) {
          _state.value = UiState.Error("Invalid server response")
        } else {
          _state.value = UiState.Success(parsed)
        }
      } catch (e: Exception) {
        _state.value = UiState.Error(e.message ?: "Failed to start reading")
      }
    }
  }

  fun clear() { _state.value = null }
}

data class StartReadingResponse(
  val data: StartReadingData?
)

data class StartReadingData(
  val format: String?,
  val title: String?,
  val to_restrict: Int?,
  val is_open_licensed: Int?,
  val cover_img_front: String?,
  val cover_img_front_public_id: String?,
  val cover_img_back: String?,
  val cover_img_back_public_id: String?,
  val about_book: String?,
  val about_author: String?,
  val pagecount: Int?,
  val wordcount: Int?,
  val tags: String?,
  val publish_status: String?,
  val price: String?,
  val sponsored_status: String?,
  val createdAt: String?,
  val updatedAt: String?,
  val uuid: String?,
  val price_ngn: String?,
  val price_usd: String?,
  val is_local: Int?,
  val publisher_uuid: String?,
  val book_uuid: String?,
  val rating: Double?,
  val isBookmarked: Boolean?,
  val isDownloaded: Boolean?,
  val reads: Int?,
  val reviewcount: Int?,
  val publisher_firstname: String?,
  val publisher_lastname: String?,
  val publisher_address: String?,
  val readingProgress: Int?,
  val amountOfReads: Int?,
  val parts: List<StartReadingPart>?,
  val publishedAt: String?,
  val has_voicebook: Boolean?
)

data class StartReadingPart(
  val part_uuid: String?,
  val title: String?,
  val content: String?,
  val part_number: Int?,
  val createdAt: String?,
  val updatedAt: String?
)



