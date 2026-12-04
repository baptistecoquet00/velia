package com.velia.velia.card.domain.usecase

import com.velia.velia.card.data.CardRepository
import com.velia.velia.card.domain.model.Card
import com.velia.velia.card.domain.model.NoCardException
import com.velia.velia.card.domain.stateflow.MutableCardStateFlow

class GetCardUseCase(
    private val repository: CardRepository,
    private val state: MutableCardStateFlow,
) {
    suspend operator fun invoke(userId: Int): Result<Card> =
        repository.getCards(userId)
            .mapCatching { cards -> cards.firstOrNull() ?: throw NoCardException() }
            .onSuccess { state.set(it) }
}
