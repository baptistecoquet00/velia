package com.velia.velia.card.data

import com.velia.velia.card.domain.model.Card

interface CardRepository {
    suspend fun getCards(userId: Int): Result<List<Card>>
    suspend fun updateCard(cardId: Int, patch: CardPatchBody): Result<Card>
    suspend fun getCode(cardId: Int): Result<String>
}
