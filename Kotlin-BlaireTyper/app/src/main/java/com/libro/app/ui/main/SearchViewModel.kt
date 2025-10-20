package com.libro.app.ui.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libro.app.common.UiState
import com.libro.app.data.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {
    
    companion object {
        private const val TAG = "SearchViewModel"
    }
    
    private val _searchState = MutableStateFlow<UiState<List<HomeBook>>?>(null)
    val searchState: StateFlow<UiState<List<HomeBook>>?> = _searchState.asStateFlow()
    
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()
    
    fun searchBooks(query: String) {
        Log.d(TAG, "searchBooks called with query: '$query'")
        
        if (query.isBlank()) {
            Log.d(TAG, "Query is blank, clearing search state")
            _searchState.value = null
            return
        }
        
        Log.d(TAG, "Starting search process for query: '$query'")
        _isSearching.value = true
        _searchState.value = UiState.Loading
        Log.d(TAG, "Search state set to Loading")
        
        viewModelScope.launch {
            Log.d(TAG, "Launching search coroutine")
            searchRepository.searchBooks(query).fold(
                onSuccess = { books ->
                    Log.d(TAG, "Search successful, found ${books.size} books")
                    _searchState.value = UiState.Success(books)
                    Log.d(TAG, "Search state set to Success with ${books.size} books")
                },
                onFailure = { error ->
                    Log.e(TAG, "Search failed: ${error.message}", error)
                    _searchState.value = UiState.Error(error.message ?: "Search failed")
                    Log.d(TAG, "Search state set to Error: ${error.message}")
                }
            )
            _isSearching.value = false
            Log.d(TAG, "Search process completed, isSearching set to false")
        }
    }
    
    fun clearSearch() {
        Log.d(TAG, "clearSearch called")
        _searchState.value = null
        Log.d(TAG, "Search state cleared")
    }
}
