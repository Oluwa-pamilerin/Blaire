package com.libro.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libro.app.common.UiState
import com.libro.app.data.local.TokenManager
import com.libro.app.data.remote.ApiClient
import com.libro.app.data.remote.AuthResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
  private val apiClient: ApiClient,
  private val tokenManager: TokenManager
) : ViewModel() {

  private val _state = MutableStateFlow<UiState<AuthResponse>?>(null)
  val state: StateFlow<UiState<AuthResponse>?> = _state.asStateFlow()

  fun register(phone: String, username: String, password: String) {
    _state.value = UiState.Loading
    viewModelScope.launch {
      try {
        val body = """
          {"phone":"$phone","username":"$username","password":"$password"}
        """.trimIndent()

        val json = apiClient.request(
          url = "http://54.229.28.74:4000/api/auth/register",
          method = "POST",
          jsonBody = body,
          headers = mapOf("Content-Type" to "application/json")
        )

        val moshi = Moshi.Builder()
          .add(KotlinJsonAdapterFactory())
          .build()
        val adapter = moshi.adapter(AuthResponse::class.java)
        val resp = adapter.fromJson(json)

        if (resp == null) {
          _state.value = UiState.Error("Invalid server response")
          return@launch
        }

        // Save tokens
        tokenManager.saveTokens(resp.tokens.accessToken, resp.tokens.refreshToken)
        _state.value = UiState.Success(resp)
      } catch (e: Exception) {
        _state.value = UiState.Error(e.message ?: "Registration failed")
      }
    }
  }

  fun clear() {
    _state.value = null
  }
}


