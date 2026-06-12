package com.trueskill.hrms.feature.profile.data.repository

import android.content.Context
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.core.network.toMultipart
import com.trueskill.hrms.feature.profile.data.remote.ProfileApi
import com.trueskill.hrms.feature.profile.data.remote.dto.ProfileDto
import com.trueskill.hrms.feature.profile.data.remote.dto.UpdateProfileRequest
import com.trueskill.hrms.feature.profile.domain.model.Profile
import com.trueskill.hrms.feature.profile.domain.repository.ProfileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val api: ProfileApi,
    @ApplicationContext private val context: Context,
) : ProfileRepository {

    override suspend fun getProfile(): Resource<Profile> =
        map(safeApiCall { api.getProfile() })

    override suspend fun uploadAvatar(fileUri: String): Resource<Unit> {
        val part = context.toMultipart(fileUri, "file")
            ?: return Resource.Error("Couldn't read the selected image")
        return when (val r = safeApiCall { api.uploadAvatar(part) }) {
            is Resource.Success -> Resource.Success(Unit)
            is Resource.Error -> r
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun updateProfile(
        fullName: String,
        phone: String?,
        address: String?,
        pincode: String?,
    ): Resource<Profile> =
        map(safeApiCall { api.updateProfile(UpdateProfileRequest(fullName, phone, address, pincode)) })

    private fun map(res: Resource<ProfileDto>): Resource<Profile> = when (res) {
        is Resource.Success -> Resource.Success(res.data.toDomain())
        is Resource.Error -> res
        Resource.Loading -> Resource.Loading
    }
}

private fun ProfileDto.toDomain() = Profile(
    fullName = fullName,
    email = email,
    phone = phone,
    address = address,
    pincode = pincode,
    department = department,
    designation = designation,
    employeeCode = employeeCode,
    avatarUrl = avatarUrl,
)
