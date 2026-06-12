package com.trueskill.hrms.feature.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val fullName: String,
    val email: String,
    val phone: String? = null,
    val password: String,
)

@Serializable
data class RegisterResponse(
    val id: String,
    val email: String,
    val status: String,
)

@Serializable
data class LoginRequest(
    val identifier: String,
    val password: String,
)

@Serializable
data class UserDto(
    val id: String,
    val email: String,
    val role: String,
    val status: String,
    val employeeCode: String? = null,
)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val user: UserDto,
)

@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class Tokens(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
)

@Serializable
data class ChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String,
)

@Serializable
data class ForgotPasswordRequest(val email: String)

@Serializable
data class VerifyEmailRequest(val email: String, val otp: String)

@Serializable
data class ResetPasswordRequest(val token: String, val newPassword: String)

@Serializable
data class SimpleResult(
    val changed: Boolean? = null,
    val sent: Boolean? = null,
    val reset: Boolean? = null,
)
