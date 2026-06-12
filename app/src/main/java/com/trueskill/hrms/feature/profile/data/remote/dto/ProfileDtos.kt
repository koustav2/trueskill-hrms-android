package com.trueskill.hrms.feature.profile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    val fullName: String,
    val email: String,
    val phone: String? = null,
    val address: String? = null,
    val pincode: String? = null,
    val department: String? = null,
    val designation: String? = null,
    val employeeCode: String? = null,
    val avatarUrl: String? = null,
    val status: String? = null,
)

@Serializable
data class UpdateProfileRequest(
    val fullName: String,
    val phone: String? = null,
    val address: String? = null,
    val pincode: String? = null,
)
