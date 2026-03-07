package com.app.mealsight.data.repository

import com.app.mealsight.data.api.ApiService
import com.app.mealsight.data.model.ApiError
import com.app.mealsight.data.model.UserResponse
import com.app.mealsight.data.model.UserUpdateRequest
import com.google.gson.Gson
import retrofit2.HttpException

class UserRepository(private val apiService: ApiService) {

    suspend fun getCurrentUser(): Result<UserResponse> {
        return try {
            val user = apiService.getCurrentUser()
            Result.success(user)
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMsg = try {
                Gson().fromJson(errorBody, ApiError::class.java)?.detail ?: "Failed to load profile"
            } catch (_: Exception) {
                "Failed to load profile"
            }
            Result.failure(Exception(errorMsg))
        } catch (e: Exception) {
            Result.failure(Exception("Connection error. Please check your network."))
        }
    }

    suspend fun updateProfile(fullName: String?, email: String?): Result<UserResponse> {
        return try {
            val user = apiService.updateCurrentUser(UserUpdateRequest(fullName, email))
            Result.success(user)
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMsg = try {
                Gson().fromJson(errorBody, ApiError::class.java)?.detail ?: "Update failed"
            } catch (_: Exception) {
                "Update failed"
            }
            Result.failure(Exception(errorMsg))
        } catch (e: Exception) {
            Result.failure(Exception("Connection error. Please check your network."))
        }
    }
}
