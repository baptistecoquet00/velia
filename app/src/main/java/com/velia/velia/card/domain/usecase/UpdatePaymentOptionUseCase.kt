package com.velia.velia.card.domain.usecase

import com.velia.velia.card.data.CardPatchBody
import com.velia.velia.card.data.CardRepository
import com.velia.velia.card.domain.model.Card
import com.velia.velia.card.domain.model.CardBlockedException
import com.velia.velia.card.domain.model.NoCardException
import com.velia.velia.card.domain.model.PaymentOption
import com.velia.velia.card.domain.model.isEnabled
import com.velia.velia.card.domain.stateflow.MutableCardStateFlow

class UpdatePaymentOptionUseCase(
    private val repository: CardRepository,
    private val state: MutableCardStateFlow,
) {
    suspend operator fun invoke(option: PaymentOption, enabled: Boolean): Result<Card> {
        val current = state.card.value ?: return Result.failure(NoCardException())
        if (current.isEnabled(option) == enabled) return Result.success(current)
        if (!state.setPaymentOption(option, enabled)) return Result.failure(CardBlockedException())
        return repository.updateCard(current.id, CardPatchBody.paymentOption(option, enabled))
            .onSuccess { state.set(it) }
            .onFailure { state.revertPaymentOption(option, current.isEnabled(option)) }
    }
}
