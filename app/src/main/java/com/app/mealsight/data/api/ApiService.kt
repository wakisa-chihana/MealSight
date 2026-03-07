package com.app.mealsight.data.api

import com.app.mealsight.data.model.*
import retrofit2.http.*

interface ApiService {

    // ==================== Auth Endpoints ====================

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthSuccessResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthSuccessResponse

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: TokenRefreshRequest): RefreshResponse

    @POST("auth/logout")
    suspend fun logout(@Body request: LogoutRequest): Map<String, String>

    @GET("auth/me")
    suspend fun getMe(): UserResponse

    // ==================== User Endpoints ====================

    @GET("users/me")
    suspend fun getCurrentUser(): UserResponse

    @PUT("users/me")
    suspend fun updateCurrentUser(@Body request: UserUpdateRequest): UserResponse

    // ==================== Health Endpoint ====================

    @GET("health")
    suspend fun healthCheck(): Map<String, String>
}
