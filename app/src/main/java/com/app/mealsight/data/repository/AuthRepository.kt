package com.app.mealsight.data.repository

import com.app.mealsight.data.api.ApiService
import com.app.mealsight.data.local.SessionManager
import com.app.mealsight.data.model.*
import com.google.gson.Gson
import retrofit2.HttpException

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    suspend fun login(email: String, password: String): Result<AuthSuccessResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            sessionManager.saveTokens(response.accessToken, response.refreshToken)
            sessionManager.saveUserInfo(response.user.id, response.user.fullName, response.user.email)
            Result.success(response)
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMsg = try {
                Gson().fromJson(errorBody, ApiError::class.java)?.detail ?: "Login failed"
            } catch (_: Exception) {
                "Login failed. Please check your credentials."
            }
            Result.failure(Exception(errorMsg))
        } catch (e: Exception) {
            Result.failure(Exception("Connection error. Please check your network."))
        }
    }

    suspend fun register(fullName: String, email: String, password: String, phoneNumber: String? = null): Result<AuthSuccessResponse> {
        return try {
            val response = apiService.register(RegisterRequest(email, password, fullName, phoneNumber))
            sessionManager.saveTokens(response.accessToken, response.refreshToken)
            sessionManager.saveUserInfo(response.user.id, response.user.fullName, response.user.email)
            Result.success(response)
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMsg = try {
                Gson().fromJson(errorBody, ApiError::class.java)?.detail ?: "Registration failed"
            } catch (_: Exception) {
                "Registration failed. This email may already be in use."
            }
            Result.failure(Exception(errorMsg))
        } catch (e: Exception) {
            Result.failure(Exception("Connection error. Please check your network."))
        }
    }

    suspend fun logout(): Result<Unit> {
        return try {
            val refreshToken = sessionManager.getRefreshToken()
            if (refreshToken != null) {
                apiService.logout(LogoutRequest(refreshToken))
            }
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            // Always clear local session even if API call fails
            sessionManager.clearSession()
            Result.success(Unit)
        }
    }

    suspend fun refreshToken(): Result<String> {
        return try {
            val refreshToken = sessionManager.getRefreshToken()
                ?: return Result.failure(Exception("No refresh token"))
            val response = apiService.refreshToken(TokenRefreshRequest(refreshToken))
            sessionManager.saveTokens(response.accessToken, refreshToken)
            Result.success(response.accessToken)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMe(): Result<UserResponse> {
        return try {
            val user = apiService.getMe()
            sessionManager.saveUserInfo(user.id, user.fullName, user.email)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
