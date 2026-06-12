package com.trueskill.hrms.feature.profile.domain.repository

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.profile.domain.model.Profile

interface ProfileRepository {
    suspend fun getProfile(): Resource<Profile>
    suspend fun updateProfile(
        fullName: String,
        phone: String?,
        address: String?,
        pincode: String?,
    ): Resource<Profile>

    suspend fun uploadAvatar(fileUri: String): Resource<Unit>
}
