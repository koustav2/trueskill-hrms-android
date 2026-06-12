package com.trueskill.hrms.feature.auth.domain.model

/** Domain model for an authenticated session. */
data class AuthSession(
    val userId: String,
    val email: String,
    val role: String,
    val status: String,
    val employeeCode: String?,
)
