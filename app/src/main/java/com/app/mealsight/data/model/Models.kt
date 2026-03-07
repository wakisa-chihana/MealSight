package com.app.mealsight.data.model

import com.google.gson.annotations.SerializedName

// ==================== Auth Models ====================

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    @SerializedName("full_name")
    val fullName: String,
    @SerializedName("phone_number")
    val phoneNumber: String? = null
)

data class TokenRefreshRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)

data class LogoutRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)

data class AuthSuccessResponse(
    val user: UserResponse,
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String,
    @SerializedName("token_type")
    val tokenType: String = "bearer"
)

data class RefreshResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("token_type")
    val tokenType: String = "bearer"
)

// ==================== User Models ====================

data class UserResponse(
    val id: Int,
    val email: String,
    @SerializedName("full_name")
    val fullName: String,
    @SerializedName("is_active")
    val isActive: Boolean = true,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class UserUpdateRequest(
    @SerializedName("full_name")
    val fullName: String? = null,
    val email: String? = null
)

// ==================== Meal Models ====================

data class MealEntry(
    val id: String,
    val imageUri: String,
    val mealType: String, // "Breakfast", "Lunch", "Dinner", "Snack"
    val dateTime: String,
    val detectedFoods: List<DetectedFood> = emptyList(),
    val nutritionScore: Int = 0, // 0-100
    val recommendation: String = "",
    val childName: String = ""
)

data class DetectedFood(
    val name: String,
    val confidence: Float,
    val calories: Int = 0,
    val protein: Float = 0f,
    val carbs: Float = 0f,
    val fat: Float = 0f,
    val portionSize: String = ""
)

data class NutritionSummary(
    val totalCalories: Int = 0,
    val totalProtein: Float = 0f,
    val totalCarbs: Float = 0f,
    val totalFat: Float = 0f,
    val diversityScore: Int = 0,
    val mealsToday: Int = 0,
    val mealsThisWeek: Int = 0
)

// ==================== API Error Model ====================

data class ApiError(
    val detail: String? = null,
    val message: String? = null
)
