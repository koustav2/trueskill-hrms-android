package com.trueskill.hrms.feature.auth.domain.repository

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.auth.domain.model.AuthSession

interface AuthRepository {
    suspend fun login(identifier: String, password: String): Resource<AuthSession>
    suspend fun register(fullName: String, email: String, phone: String?, password: String): Resource<String>
    suspend fun verifyEmail(email: String, otp: String): Resource<Unit>
    suspend fun resendOtp(email: String): Resource<Unit>
    suspend fun changePassword(oldPassword: String, newPassword: String): Resource<Unit>
    suspend fun forgotPassword(email: String): Resource<Unit>
    suspend fun resetPassword(token: String, newPassword: String): Resource<Unit>
    suspend fun logout()
}
