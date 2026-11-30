package com.velia.velia.user.domain.usecase

import com.velia.velia.core.session.SessionStateFlow
import com.velia.velia.user.data.UserRepository
import com.velia.velia.user.domain.model.User

class GetCurrentUserUseCase(
    private val repository: UserRepository,
    private val session: SessionStateFlow,
) {
    suspend operator fun invoke(): Result<User> {
        val userId = session.session.value?.userId
            ?: return Result.failure(IllegalStateException("Aucun utilisateur connecté"))
        return repository.getUser(userId)
    }
}
