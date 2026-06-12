package com.trueskill.hrms.feature.profile.domain.usecase

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.profile.domain.model.Profile
import com.trueskill.hrms.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(private val repo: ProfileRepository) {
    suspend operator fun invoke(): Resource<Profile> = repo.getProfile()
}

class UpdateProfileUseCase @Inject constructor(private val repo: ProfileRepository) {
    suspend operator fun invoke(
        fullName: String,
        phone: String?,
        address: String?,
        pincode: String?,
    ): Resource<Profile> {
        if (fullName.isBlank()) return Resource.Error("Full name is required")
        return repo.updateProfile(fullName.trim(), phone, address, pincode)
    }
}

class UploadAvatarUseCase @Inject constructor(private val repo: ProfileRepository) {
    suspend operator fun invoke(fileUri: String): Resource<Unit> = repo.uploadAvatar(fileUri)
}
