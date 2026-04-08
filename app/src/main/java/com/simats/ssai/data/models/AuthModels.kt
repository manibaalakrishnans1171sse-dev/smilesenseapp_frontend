package com.simats.ssai.data.models

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val name: String,
    @SerializedName("clinic_name") val clinicName: String?
)

data class AuthResponse(
    val access_token: String,
    val user: UserDto
)

data class UserDto(
    val id: Int,
    val email: String,
    val name: String?,
    @SerializedName("clinic_name") val clinicName: String?
)

data class ForgotPasswordRequest(
    val email: String
)

data class ResetPasswordRequest(
    val email: String,
    @SerializedName("otp") val token: String,
    @SerializedName("new_password") val newPassword: String
)

data class MessageResponse(
    val message: String
)
