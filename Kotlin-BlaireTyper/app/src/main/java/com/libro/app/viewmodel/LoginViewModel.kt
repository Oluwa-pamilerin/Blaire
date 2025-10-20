package com.libro.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libro.app.common.UiState
import com.libro.app.data.SimpleAuthService
import com.libro.app.data.remote.AuthResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
  private val authService: SimpleAuthService
) : ViewModel() {

  private val _state = MutableStateFlow<UiState<AuthResponse>?>(null)
  val state: StateFlow<UiState<AuthResponse>?> = _state.asStateFlow()

  fun login(emailOrPhone: String, password: String) {
    viewModelScope.launch {
      authService.login(emailOrPhone, password).collect { uiState ->
        _state.value = uiState
      }
    }
  }

  fun clear() { _state.value = null }
}


