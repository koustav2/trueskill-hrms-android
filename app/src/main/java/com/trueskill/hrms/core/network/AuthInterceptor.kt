package com.trueskill.hrms.core.network

import com.trueskill.hrms.core.datastore.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/** Attaches the Bearer access token to outgoing requests (except auth endpoints). */
@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val skip = path.contains("/auth/login") ||
            path.contains("/auth/register") ||
            path.contains("/auth/refresh") ||
            path.contains("/auth/verify-email") ||
            path.contains("/auth/forgot-password") ||
            path.contains("/auth/reset-password")

        if (skip) return chain.proceed(request)

        val token = runBlocking { sessionManager.accessToken() }
        val newRequest = if (!token.isNullOrEmpty()) {
            request.newBuilder().addHeader("Authorization", "Bearer $token").build()
        } else {
            request
        }
        return chain.proceed(newRequest)
    }
}
