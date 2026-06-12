package com.trueskill.hrms.feature.profile.domain.model

data class Profile(
    val fullName: String,
    val email: String,
    val phone: String?,
    val address: String?,
    val pincode: String?,
    val department: String?,
    val designation: String?,
    val employeeCode: String?,
    val avatarUrl: String?,
)
