package com.trueskill.hrms

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.auth.domain.model.AuthSession
import com.trueskill.hrms.feature.auth.domain.repository.AuthRepository
import com.trueskill.hrms.feature.auth.domain.usecase.LoginUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fake repository keeps the test pure-JVM (no mocking framework / Android needed). */
private class FakeAuthRepository(
    private val loginResult: Resource<AuthSession>,
) : AuthRepository {
    var loginCalled = false
    override suspend fun login(identifier: String, password: String): Resource<AuthSession> {
        loginCalled = true
        return loginResult
    }
    override suspend fun register(fullName: String, email: String, phone: String?, password: String) =
        Resource.Success("ok")
    override suspend fun verifyEmail(email: String, otp: String) = Resource.Success(Unit)
    override suspend fun resendOtp(email: String) = Resource.Success(Unit)
    override suspend fun changePassword(oldPassword: String, newPassword: String) = Resource.Success(Unit)
    override suspend fun forgotPassword(email: String) = Resource.Success(Unit)
    override suspend fun resetPassword(token: String, newPassword: String) = Resource.Success(Unit)
    override suspend fun logout() {}
}

class LoginUseCaseTest {

    private val session = AuthSession("u1", "a@b.com", "EMPLOYEE", "ACTIVE", "EMP1001")

    @Test
    fun `blank identifier short-circuits before hitting repository`() = runTest {
        val repo = FakeAuthRepository(Resource.Success(session))
        val result = LoginUseCase(repo)("", "Passw0rd@123")
        assertTrue(result is Resource.Error)
        assertEquals(false, repo.loginCalled)
    }

    @Test
    fun `blank password short-circuits`() = runTest {
        val repo = FakeAuthRepository(Resource.Success(session))
        val result = LoginUseCase(repo)("EMP1001", "")
        assertTrue(result is Resource.Error)
        assertEquals(false, repo.loginCalled)
    }

    @Test
    fun `valid input delegates to repository and returns session`() = runTest {
        val repo = FakeAuthRepository(Resource.Success(session))
        val result = LoginUseCase(repo)("EMP1001", "Passw0rd@123")
        assertTrue(result is Resource.Success)
        assertEquals("EMP1001", (result as Resource.Success).data.employeeCode)
        assertTrue(repo.loginCalled)
    }
}
