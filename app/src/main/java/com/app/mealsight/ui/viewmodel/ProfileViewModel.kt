package com.app.mealsight.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.app.mealsight.MealSightApp
import com.app.mealsight.data.model.UserResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MealSightApp
    private val userRepository = app.userRepository
    private val authRepository = app.authRepository
    val sessionManager = app.sessionManager

    private val _user = MutableStateFlow<UserResponse?>(null)
    val user: StateFlow<UserResponse?> = _user.asStateFlow()

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var successMessage by mutableStateOf<String?>(null)

    // Edit fields
    var editName by mutableStateOf("")
    var editEmail by mutableStateOf("")
    var isEditing by mutableStateOf(false)

    private val _logoutEvent = MutableStateFlow(false)
    val logoutEvent: StateFlow<Boolean> = _logoutEvent.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = userRepository.getCurrentUser()
            isLoading = false
            result.fold(
                onSuccess = { user ->
                    _user.value = user
                    editName = user.fullName
                    editEmail = user.email
                },
                onFailure = {
                    errorMessage = it.message
                }
            )
        }
    }

    fun startEditing() {
        val currentUser = _user.value
        if (currentUser != null) {
            editName = currentUser.fullName
            editEmail = currentUser.email
        }
        isEditing = true
    }

    fun cancelEditing() {
        isEditing = false
        errorMessage = null
    }

    fun saveProfile() {
        if (editName.isBlank()) {
            errorMessage = "Name cannot be empty"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = userRepository.updateProfile(editName.trim(), editEmail.trim())
            isLoading = false
            result.fold(
                onSuccess = { user ->
                    _user.value = user
                    isEditing = false
                    successMessage = "Profile updated successfully"
                    // Update session info
                    sessionManager.saveUserInfo(user.id, user.fullName, user.email)
                },
                onFailure = {
                    errorMessage = it.message
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            isLoading = true
            authRepository.logout()
            isLoading = false
            _logoutEvent.value = true
        }
    }

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    fun consumeLogoutEvent() {
        _logoutEvent.value = false
    }
}
