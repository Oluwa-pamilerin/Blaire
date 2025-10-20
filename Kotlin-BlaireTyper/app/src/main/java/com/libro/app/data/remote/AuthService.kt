package com.libro.app.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("auth/login")
    suspend fun login(@Body request: AuthRequest): AuthResponse
    
    @POST("auth/register")
    suspend fun register(@Body request: AuthRequest): AuthResponse
    
    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): AuthResponse
    
    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): ForgotPasswordResponse
}

data class AuthRequest(
    val emailOrPhone: String,
    val password: String
)

data class AuthResponse(
    val message: String,
    val data: UserDto,
    val tokens: TokenResponse
)

data class TokenResponse(
    val accessToken: String,
    val refreshToken: String
)

data class UserDto(
    val uuid: String,
    val email: String?,
    val firstname: String?,
    val lastname: String?,
    val username: String,
    val user_address: String?,
    val phone: String?,
    val isVerified: Int,
    val genre_of_interest: String?,
    val profile_pic: String?,
    val bio: String?,
    val status: String,
    val createdAt: String,
    val updatedAt: String?
)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class ForgotPasswordRequest(
    val email: String
)

data class ForgotPasswordResponse(
    val message: String
)

data class ErrorResponse(
    val message: String,
    val error: String
)
