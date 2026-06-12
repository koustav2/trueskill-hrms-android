package com.trueskill.hrms.feature.auth.data.repository

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.datastore.SessionManager
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.feature.auth.data.remote.AuthApi
import com.trueskill.hrms.feature.auth.data.remote.dto.ChangePasswordRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.ForgotPasswordRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.LoginRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.RefreshRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.RegisterRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.ResetPasswordRequest
import com.trueskill.hrms.feature.auth.data.remote.dto.VerifyEmailRequest
import com.trueskill.hrms.feature.auth.domain.model.AuthSession
import com.trueskill.hrms.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val sessionManager: SessionManager,
) : AuthRepository {

    override suspend fun login(identifier: String, password: String): Resource<AuthSession> {
        return when (val res = safeApiCall { api.login(LoginRequest(identifier, password)) }) {
            is Resource.Success -> {
                val d = res.data
                sessionManager.saveSession(
                    accessToken = d.accessToken,
                    refreshToken = d.refreshToken,
                    userId = d.user.id,
                    employeeCode = d.user.employeeCode,
                    role = d.user.role,
                    status = d.user.status,
                )
                Resource.Success(
                    AuthSession(
                        userId = d.user.id,
                        email = d.user.email,
                        role = d.user.role,
                        status = d.user.status,
                        employeeCode = d.user.employeeCode,
                    )
                )
            }
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String?,
        password: String,
    ): Resource<String> {
        return when (val res = safeApiCall { api.register(RegisterRequest(fullName, email, phone, password)) }) {
            is Resource.Success -> Resource.Success(res.data.email)
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun verifyEmail(email: String, otp: String): Resource<Unit> {
        return when (val res = safeApiCall { api.verifyEmail(VerifyEmailRequest(email, otp)) }) {
            is Resource.Success -> {
                // Auto-login: persist the session returned by the verify endpoint.
                val d = res.data
                sessionManager.saveSession(
                    accessToken = d.accessToken,
                    refreshToken = d.refreshToken,
                    userId = d.user.id,
                    employeeCode = d.user.employeeCode,
                    role = d.user.role,
                    status = d.user.status,
                )
                Resource.Success(Unit)
            }
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun resendOtp(email: String): Resource<Unit> {
        return when (val res = safeApiCall { api.resendOtp(ForgotPasswordRequest(email)) }) {
            is Resource.Success -> Resource.Success(Unit)
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun changePassword(oldPassword: String, newPassword: String): Resource<Unit> {
        return when (val res = safeApiCall { api.changePassword(ChangePasswordRequest(oldPassword, newPassword)) }) {
            is Resource.Success -> Resource.Success(Unit)
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun forgotPassword(email: String): Resource<Unit> {
        return when (val res = safeApiCall { api.forgotPassword(ForgotPasswordRequest(email)) }) {
            is Resource.Success -> Resource.Success(Unit)
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun resetPassword(token: String, newPassword: String): Resource<Unit> {
        return when (val res = safeApiCall { api.resetPassword(ResetPasswordRequest(token, newPassword)) }) {
            is Resource.Success -> Resource.Success(Unit)
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun logout() {
        // Best-effort server-side revocation of the refresh token, then clear locally.
        val refresh = sessionManager.refreshToken()
        if (!refresh.isNullOrEmpty()) {
            runCatching { api.logout(RefreshRequest(refresh)) }
        }
        sessionManager.clear()
    }
}
