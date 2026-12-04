package com.velia.velia.card.domain.usecase

import com.velia.velia.card.data.CardRepository
import com.velia.velia.card.domain.model.NoCardException
import com.velia.velia.card.domain.stateflow.MutableCardStateFlow

class RevealCardCodeUseCase(
    private val repository: CardRepository,
    private val state: MutableCardStateFlow,
) {
    suspend operator fun invoke(): Result<String> {
        val current = state.card.value ?: return Result.failure(NoCardException())
        return repository.getCode(current.id).onSuccess { state.revealCode(it) }
    }
}
