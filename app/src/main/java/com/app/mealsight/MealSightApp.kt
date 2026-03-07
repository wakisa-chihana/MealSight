package com.app.mealsight

import android.app.Application
import com.app.mealsight.data.api.ApiService
import com.app.mealsight.data.api.RetrofitClient
import com.app.mealsight.data.local.SessionManager
import com.app.mealsight.data.repository.AuthRepository
import com.app.mealsight.data.repository.UserRepository

class MealSightApp : Application() {

    lateinit var sessionManager: SessionManager
        private set

    lateinit var apiService: ApiService
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var userRepository: UserRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        sessionManager = SessionManager(this)
        apiService = RetrofitClient.create(sessionManager)
        authRepository = AuthRepository(apiService, sessionManager)
        userRepository = UserRepository(apiService)
    }

    companion object {
        lateinit var instance: MealSightApp
            private set
    }
}
