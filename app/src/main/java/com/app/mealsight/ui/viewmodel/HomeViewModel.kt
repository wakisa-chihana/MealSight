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

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MealSightApp
    private val userRepository = app.userRepository
    private val sessionManager = app.sessionManager

    private val _user = MutableStateFlow<UserResponse?>(null)
    val user: StateFlow<UserResponse?> = _user.asStateFlow()

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun loadCurrentUser() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = userRepository.getCurrentUser()
            isLoading = false
            result.fold(
                onSuccess = { userResponse ->
                    _user.value = userResponse
                    // Keep session in sync
                    sessionManager.saveUserInfo(
                        userResponse.id,
                        userResponse.fullName,
                        userResponse.email
                    )
                },
                onFailure = {
                    errorMessage = it.message
                }
            )
        }
    }
}
