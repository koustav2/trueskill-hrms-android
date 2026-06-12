package com.trueskill.hrms.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "trueskill_session")

/**
 * Persists auth session (tokens + identity) in DataStore.
 * Tokens are app-private; on Android this storage is sandboxed per-app.
 */
@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
        val USER_ID = stringPreferencesKey("user_id")
        val EMPLOYEE_CODE = stringPreferencesKey("employee_code")
        val ROLE = stringPreferencesKey("role")
        val STATUS = stringPreferencesKey("status")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { !it[Keys.ACCESS].isNullOrEmpty() }
    val role: Flow<String?> = context.dataStore.data.map { it[Keys.ROLE] }
    val status: Flow<String?> = context.dataStore.data.map { it[Keys.STATUS] }

    suspend fun accessToken(): String? = context.dataStore.data.first()[Keys.ACCESS]
    suspend fun refreshToken(): String? = context.dataStore.data.first()[Keys.REFRESH]
    suspend fun userStatus(): String? = context.dataStore.data.first()[Keys.STATUS]

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        userId: String,
        employeeCode: String?,
        role: String,
        status: String,
    ) {
        context.dataStore.edit {
            it[Keys.ACCESS] = accessToken
            it[Keys.REFRESH] = refreshToken
            it[Keys.USER_ID] = userId
            it[Keys.EMPLOYEE_CODE] = employeeCode.orEmpty()
            it[Keys.ROLE] = role
            it[Keys.STATUS] = status
        }
    }

    suspend fun saveStatus(status: String) {
        context.dataStore.edit { it[Keys.STATUS] = status }
    }

    suspend fun updateTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit {
            it[Keys.ACCESS] = accessToken
            it[Keys.REFRESH] = refreshToken
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
