package com.velia.velia.user.domain.usecase

import com.velia.velia.core.session.MutableSessionStateFlow
import com.velia.velia.core.session.Session
import com.velia.velia.user.data.UserRepository
import com.velia.velia.user.domain.model.User

class LoginUseCase(
    private val repository: UserRepository,
    private val session: MutableSessionStateFlow,
) {
    suspend operator fun invoke(clientId: String, secretCode: String): Result<User> =
        repository.login(clientId, secretCode).onSuccess { user ->
            session.open(Session(userId = user.id, firstName = user.firstName, lastName = user.lastName))
        }
}
