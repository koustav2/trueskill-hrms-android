package com.trueskill.hrms.feature.notices.data

import com.trueskill.hrms.core.network.ApiEnvelope
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

@Serializable
data class NoticeDto(val id: String, val title: String, val body: String, val createdAt: String? = null)

@Serializable
data class NotificationDto(val id: String, val title: String, val body: String? = null, val read: Boolean = false, val createdAt: String? = null)

interface NoticesApi {
    @GET("notices")
    suspend fun notices(): ApiEnvelope<List<NoticeDto>>

    @GET("notifications")
    suspend fun notifications(): ApiEnvelope<List<NotificationDto>>

    @PATCH("notifications/{id}/read")
    suspend fun markRead(@Path("id") id: String): ApiEnvelope<kotlinx.serialization.json.JsonElement>
}
