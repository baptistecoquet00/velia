package com.velia.velia.card.domain.usecase

import com.velia.velia.card.data.CardPatchBody
import com.velia.velia.card.data.CardRepository
import com.velia.velia.card.domain.model.Card
import com.velia.velia.card.domain.model.NoCardException
import com.velia.velia.card.domain.stateflow.MutableCardStateFlow

class ToggleBlockCardUseCase(
    private val repository: CardRepository,
    private val state: MutableCardStateFlow,
) {
    suspend operator fun invoke(): Result<Card> {
        val current = state.card.value ?: return Result.failure(NoCardException())
        val target = !current.blocked
        state.setBlocked(target)
        return repository.updateCard(current.id, CardPatchBody.blocked(target))
            .onSuccess { state.set(it) }
            .onFailure { state.setBlocked(current.blocked) }
    }
}
