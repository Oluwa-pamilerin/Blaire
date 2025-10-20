package com.libro.app.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libro.app.common.UiState
import com.libro.app.data.remote.ApiClient
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryBooksViewModel @Inject constructor(
) : ViewModel() {

  private val _state = MutableStateFlow<UiState<List<LibraryBook>>?>(null)
  val state: StateFlow<UiState<List<LibraryBook>>?> = _state.asStateFlow()

  fun load() {
    if (_state.value is UiState.Success) return
    _state.value = UiState.Success(emptyList())
  }
}

// --- Simple data models ---
data class LibraryBook(
  val title: String,
  val cover_img_front: String?,
  val about_author: String,
  val format: String
)

// --- Minimal JSON parsing using Moshi ---
private data class LibraryResponse(val message: String?, val data: List<BookDto>?)
private data class BookDto(
  val title: String?,
  val cover_img_front: String?,
  val about_author: String?,
  val format: String?
)

private fun parseLibraryResponse(json: String): List<LibraryBook> = emptyList()
