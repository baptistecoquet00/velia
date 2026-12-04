package com.velia.velia.card.data

import com.velia.velia.card.domain.model.Card
import com.velia.velia.core.network.safeApiCall

class RemoteCardRepository(private val api: CardApi) : CardRepository {
    override suspend fun getCards(userId: Int): Result<List<Card>> =
        safeApiCall { api.getCards(userId).map { it.toDomain() } }

    override suspend fun updateCard(cardId: Int, patch: CardPatchBody): Result<Card> =
        safeApiCall { api.updateCard(cardId, patch).toDomain() }

    override suspend fun getCode(cardId: Int): Result<String> =
        safeApiCall { api.getCode(cardId).code }
}
