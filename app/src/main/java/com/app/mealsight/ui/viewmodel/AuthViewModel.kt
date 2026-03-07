package com.app.mealsight.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.app.mealsight.MealSightApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MealSightApp
    private val authRepository = app.authRepository
    val sessionManager = app.sessionManager

    // Login fields
    var loginEmail by mutableStateOf("")
    var loginPassword by mutableStateOf("")

    // Register fields
    var registerName by mutableStateOf("")
    var registerEmail by mutableStateOf("")
    var registerPhone by mutableStateOf("")
    var registerCountryCode by mutableStateOf("+1")
    var registerPassword by mutableStateOf("")
    var registerConfirmPassword by mutableStateOf("")

    // UI state
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var passwordVisible by mutableStateOf(false)
    var confirmPasswordVisible by mutableStateOf(false)

    private val _navigationEvent = MutableStateFlow<NavigationEvent?>(null)
    val navigationEvent: StateFlow<NavigationEvent?> = _navigationEvent.asStateFlow()

    fun login() {
        if (loginEmail.isBlank() || loginPassword.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = authRepository.login(loginEmail.trim(), loginPassword)
            isLoading = false
            result.fold(
                onSuccess = {
                    _navigationEvent.value = NavigationEvent.NavigateToHome
                },
                onFailure = {
                    errorMessage = it.message ?: "Login failed"
                }
            )
        }
    }

    fun register() {
        if (registerName.isBlank() || registerEmail.isBlank() ||
            registerPassword.isBlank() || registerConfirmPassword.isBlank()
        ) {
            errorMessage = "Please fill in all fields"
            return
        }

        if (registerPhone.isNotBlank() && registerPhone.length != 9) {
            errorMessage = "Phone number must be exactly 9 digits"
            return
        }

        if (registerPassword != registerConfirmPassword) {
            errorMessage = "Passwords do not match"
            return
        }

        if (registerPassword.length < 6) {
            errorMessage = "Password must be at least 6 characters"
            return
        }

        val fullPhone = if (registerPhone.isNotBlank()) {
            "${registerCountryCode}${registerPhone}"
        } else null

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = authRepository.register(
                registerName.trim(),
                registerEmail.trim(),
                registerPassword,
                fullPhone
            )
            isLoading = false
            result.fold(
                onSuccess = {
                    _navigationEvent.value = NavigationEvent.NavigateToHome
                },
                onFailure = {
                    errorMessage = it.message ?: "Registration failed"
                }
            )
        }
    }

    fun clearError() {
        errorMessage = null
    }

    fun consumeNavigationEvent() {
        _navigationEvent.value = null
    }

    sealed class NavigationEvent {
        data object NavigateToHome : NavigationEvent()
    }
}
