package com.velia.velia.user.domain.usecase

import com.velia.velia.core.network.ApiException
import com.velia.velia.core.session.Session
import com.velia.velia.core.session.mutableSessionStateFlow
import com.velia.velia.user.data.UserRepository
import com.velia.velia.user.domain.model.User
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LoginUseCaseTest {

    private val user = User(
        id = 1,
        lastName = "Martin",
        firstName = "Camille",
        clientId = "0482193755",
        email = "camille.martin@exemple.fr",
        phone = "0612345678",
        birthDate = LocalDate.of(1992, 4, 12),
        status = "Client Premium",
    )

    private class FakeUserRepository(private val result: Result<User>) : UserRepository {
        var lastCredentials: Pair<String, String>? = null

        override suspend fun login(clientId: String, secretCode: String): Result<User> {
            lastCredentials = clientId to secretCode
            return result
        }

        override suspend fun getUser(id: Int): Result<User> = result
    }

    @Test
    fun `successful login opens the session`() = runTest {
        val session = mutableSessionStateFlow()
        val repository = FakeUserRepository(Result.success(user))

        val result = LoginUseCase(repository, session)("0482193755", "123456")

        assertEquals(user, result.getOrNull())
        assertEquals("0482193755" to "123456", repository.lastCredentials)
        assertEquals(Session(userId = 1, firstName = "Camille", lastName = "Martin"), session.session.value)
    }

    @Test
    fun `failed login does not open the session`() = runTest {
        val session = mutableSessionStateFlow()
        val repository = FakeUserRepository(Result.failure(ApiException(401, "Identifiants invalides")))

        val result = LoginUseCase(repository, session)("0482193755", "000000")

        assertTrue(result.isFailure)
        assertEquals(401, (result.exceptionOrNull() as ApiException).code)
        assertNull(session.session.value)
    }

    @Test
    fun `logout closes the session`() {
        val session = mutableSessionStateFlow()
        session.open(Session(userId = 1, firstName = "Camille", lastName = "Martin"))

        LogoutUseCase(session)()

        assertNull(session.session.value)
    }
}
