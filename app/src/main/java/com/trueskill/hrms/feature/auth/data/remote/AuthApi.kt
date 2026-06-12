package com.trueskill.hrms.feature.auth.data.remote

import com.trueskill.hrms.core.network.ApiEnvelope
import com.trueskill.hrms.feature.auth.data.remote.dto.AuthResponse
import com.trueskill.hrms.feature.auth.data.remote.dto.ChangePasswordRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.ForgotPasswordRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.LoginRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.RefreshRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.RegisterRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.RegisterResponse
import com.trueskill.hrms.feature.auth.data.remote.dto.ResetPasswordRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.SimpleResult
import com.trueskill.hrms.feature.auth.data.remote.dto.Tokens
import com.trueskill.hrms.feature.auth.data.remote.dto.VerifyEmailRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiEnvelope<RegisterResponse>

    @POST("auth/verify-email")
    suspend fun verifyEmail(@Body body: VerifyEmailRequest): ApiEnvelope<AuthResponse>

    @POST("auth/resend-otp")
    suspend fun resendOtp(@Body body: ForgotPasswordRequest): ApiEnvelope<SimpleResult>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiEnvelope<AuthResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): ApiEnvelope<Tokens>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): ApiEnvelope<SimpleResult>

    @POST("auth/change-password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): ApiEnvelope<SimpleResult>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): ApiEnvelope<SimpleResult>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): ApiEnvelope<SimpleResult>
}
