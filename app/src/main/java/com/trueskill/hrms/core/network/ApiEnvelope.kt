package com.trueskill.hrms.core.network

import kotlinx.serialization.Serializable

/** Mirrors the backend response envelope: { success, message, data, error }. */
@Serializable
data class ApiEnvelope<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
    val error: kotlinx.serialization.json.JsonElement? = null,
)
