package com.trueskill.hrms.feature.auth.domain.usecase

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.common.Validators
import com.trueskill.hrms.core.common.PasswordPolicy
import com.trueskill.hrms.feature.auth.domain.model.AuthSession
import com.trueskill.hrms.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(identifier: String, password: String): Resource<AuthSession> {
        if (identifier.isBlank()) return Resource.Error("Employee ID or email is required")
        if (password.isBlank()) return Resource.Error("Password is required")
        return repo.login(identifier.trim(), password)
    }
}

class RegisterUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(
        fullName: String,
        email: String,
        phone: String?,
        password: String,
    ): Resource<String> {
        if (fullName.isBlank()) return Resource.Error("Full name is required")
        if (!Validators.isEmail(email)) return Resource.Error("Enter a valid email")
        if (!PasswordPolicy.isValid(password)) return Resource.Error("Password does not meet the requirements")
        return repo.register(fullName.trim(), email.trim(), phone?.trim().takeUnless { it.isNullOrEmpty() }, password)
    }
}

class VerifyEmailUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(email: String, otp: String): Resource<Unit> {
        if (otp.trim().length < 4) return Resource.Error("Enter the 6-digit code")
        return repo.verifyEmail(email.trim(), otp.trim())
    }
}

class ResendOtpUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(email: String) = repo.resendOtp(email.trim())
}

class ChangePasswordUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(oldPassword: String, newPassword: String, confirm: String): Resource<Unit> {
        if (oldPassword.isBlank()) return Resource.Error("Enter your old password")
        if (!PasswordPolicy.isValid(newPassword)) return Resource.Error("New password does not meet the requirements")
        if (newPassword != confirm) return Resource.Error("Passwords do not match")
        return repo.changePassword(oldPassword, newPassword)
    }
}

class ForgotPasswordUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(email: String): Resource<Unit> {
        if (!Validators.isEmail(email)) return Resource.Error("Enter a valid email")
        return repo.forgotPassword(email.trim())
    }
}

class ResetPasswordUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(token: String, newPassword: String, confirm: String): Resource<Unit> {
        if (token.isBlank()) return Resource.Error("Enter the reset code from your email")
        if (!PasswordPolicy.isValid(newPassword)) return Resource.Error("Password does not meet the requirements")
        if (newPassword != confirm) return Resource.Error("Passwords do not match")
        return repo.resetPassword(token.trim(), newPassword)
    }
}

class LogoutUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke() = repo.logout()
}
