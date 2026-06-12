package com.trueskill.hrms.core.network

import com.trueskill.hrms.core.datastore.SessionManager
import com.trueskill.hrms.feature.auth.data.remote.AuthApi
import com.trueskill.hrms.feature.auth.data.remote.dto.RefreshRequest
import dagger.Lazy
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

/**
 * On a 401, attempts to refresh the access token once using the refresh token.
 * AuthApi is injected lazily to break the OkHttp <-> Retrofit cycle.
 */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val sessionManager: SessionManager,
    private val authApi: Lazy<AuthApi>,
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null // give up after one retry

        return runBlocking {
            val refresh = sessionManager.refreshToken() ?: return@runBlocking null
            val result = runCatching { authApi.get().refresh(RefreshRequest(refresh)) }.getOrNull()
            val tokens = result?.data
            if (result?.success == true && tokens != null) {
                sessionManager.updateTokens(tokens.accessToken, tokens.refreshToken)
                response.request.newBuilder()
                    .header("Authorization", "Bearer ${tokens.accessToken}")
                    .build()
            } else {
                sessionManager.clear()
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
