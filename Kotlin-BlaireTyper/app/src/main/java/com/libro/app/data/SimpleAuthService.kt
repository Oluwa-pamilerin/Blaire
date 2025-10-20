package com.libro.app.data

import com.libro.app.common.UiState
import com.libro.app.data.local.TokenManager
import com.libro.app.data.remote.AuthRequest
import com.libro.app.data.remote.AuthResponse
import com.libro.app.data.remote.AuthService
import com.libro.app.data.remote.ErrorResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import android.util.Log
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Simplified authentication service that combines repository and service logic
 * This reduces the number of layers from 5 to 3
 */
@Singleton
class SimpleAuthService @Inject constructor(
    private val authService: AuthService,
    private val tokenManager: TokenManager
) {
    
    fun login(email: String, password: String): Flow<UiState<AuthResponse>> = flow {
        emit(UiState.Loading)
        try {
            // Direct API call - no intermediate repository layer
            val response = authService.login(AuthRequest(emailOrPhone = email, password = password))
            tokenManager.saveTokens(response.tokens.accessToken, response.tokens.refreshToken)
            emit(UiState.Success(response))
        } catch (e: HttpException) {
            // Handle HTTP errors and extract API error message
            var errorMessage = try {
                val errorBody = e.response()?.errorBody()?.string()
                if (!errorBody.isNullOrBlank()) {
                    val json = JSONObject(errorBody)
                    val concise = json.optString("error")
                    if (concise.isNotBlank()) concise else json.optString("message", "Login failed")
                } else {
                    "Login failed"
                }
            } catch (parseException: Exception) {
                "Login failed"
            }
            // Normalize specific credential errors for better UX
            val status = e.code()
            val isCredError = errorMessage.contains("incorrect", ignoreCase = true) &&
                errorMessage.contains("credential", ignoreCase = true)
            if (status == 401 || status == 400 || isCredError) {
                if (isCredError) {
                    errorMessage = "Incorrect Credentials. Please check your details and try again or create an account if you are yet to."
                }
            }
            emit(UiState.Error(errorMessage))
        } catch (e: IOException) {
            emit(UiState.Error("Network error. Please check your connection."))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Login failed"))
        }
    }

    suspend fun logout() {
        tokenManager.clearTokens()
    }
    
    fun hasValidToken(): Flow<Boolean> = tokenManager.accessToken.map { it != null }
}
