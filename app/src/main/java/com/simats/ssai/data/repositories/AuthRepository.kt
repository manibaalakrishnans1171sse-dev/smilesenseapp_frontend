package com.simats.ssai.data.repositories

import com.simats.ssai.data.api.ApiService
import com.simats.ssai.data.models.*
import retrofit2.Response

class AuthRepository(private val apiService: ApiService) {

    suspend fun login(request: LoginRequest): Response<AuthResponse> {
        return apiService.login(request)
    }

    suspend fun register(request: RegisterRequest): Response<AuthResponse> {
        return apiService.register(request)
    }

    suspend fun forgotPassword(request: ForgotPasswordRequest): Response<MessageResponse> {
        return apiService.forgotPassword(request)
    }

    suspend fun resetPassword(request: ResetPasswordRequest): Response<MessageResponse> {
        return apiService.resetPassword(request)
    }
}
