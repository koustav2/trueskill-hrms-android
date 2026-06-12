package com.trueskill.hrms.feature.profile.data.remote

import com.trueskill.hrms.core.network.ApiEnvelope
import com.trueskill.hrms.feature.profile.data.remote.dto.ProfileDto
import com.trueskill.hrms.feature.profile.data.remote.dto.UpdateProfileRequest
import kotlinx.serialization.json.JsonElement
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part

interface ProfileApi {
    @GET("me/profile")
    suspend fun getProfile(): ApiEnvelope<ProfileDto>

    @PUT("me/profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): ApiEnvelope<ProfileDto>

    @Multipart
    @POST("me/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): ApiEnvelope<JsonElement>
}
