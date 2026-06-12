package com.trueskill.hrms.core.network

import com.trueskill.hrms.core.common.Resource
import retrofit2.HttpException
import java.io.IOException

/**
 * Executes a Retrofit suspend call returning an ApiEnvelope and maps it to Resource<T>.
 * Centralizes network/HTTP error handling so repositories stay thin.
 */
suspend fun <T> safeApiCall(block: suspend () -> ApiEnvelope<T>): Resource<T> {
    return try {
        val envelope = block()
        val body = envelope.data
        if (envelope.success && body != null) {
            Resource.Success(body)
        } else {
            Resource.Error(envelope.message ?: "Request failed")
        }
    } catch (e: HttpException) {
        val msg = e.response()?.errorBody()?.string()?.let { extractMessage(it) }
        Resource.Error(msg ?: (e.message ?: "Server error"), e.code())
    } catch (_: IOException) {
        Resource.Error("No internet connection. Please try again.")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Unexpected error")
    }
}

private fun extractMessage(json: String): String? = try {
    Regex("\"message\"\\s*:\\s*\"([^\"]*)\"").find(json)?.groupValues?.get(1)
} catch (_: Exception) {
    null
}
