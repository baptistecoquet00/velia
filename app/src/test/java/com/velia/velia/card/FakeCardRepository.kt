package com.velia.velia.card

import com.velia.velia.card.data.CardPatchBody
import com.velia.velia.card.data.CardRepository
import com.velia.velia.card.domain.model.Card
import kotlinx.coroutines.CompletableDeferred
import java.math.BigDecimal
import java.time.LocalDate

class FakeCardRepository(
    var cards: List<Card> = listOf(sampleCard()),
    var code: String = "4821",
) : CardRepository {
    val patches = mutableListOf<CardPatchBody>()
    var failure: Exception? = null
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun getCards(userId: Int): Result<List<Card>> =
        failure?.let { Result.failure(it) } ?: Result.success(cards)

    override suspend fun updateCard(cardId: Int, patch: CardPatchBody): Result<Card> {
        patches += patch
        gate?.await()
        failure?.let { return Result.failure(it) }
        val current = cards.first { it.id == cardId }
        val updated = current.copy(
            blocked = patch.blocked ?: current.blocked,
            spendingLimit = patch.spendingLimit ?: current.spendingLimit,
            contactlessEnabled = patch.contactlessEnabled ?: current.contactlessEnabled,
            onlinePaymentEnabled = patch.onlinePaymentEnabled ?: current.onlinePaymentEnabled,
            foreignPaymentEnabled = patch.foreignPaymentEnabled ?: current.foreignPaymentEnabled,
        )
        cards = cards.map { if (it.id == cardId) updated else it }
        return Result.success(updated)
    }

    override suspend fun getCode(cardId: Int): Result<String> =
        failure?.let { Result.failure(it) } ?: Result.success(code)
}

fun sampleCard(blocked: Boolean = false) = Card(
    id = 1,
    accountId = 1,
    lastName = "Martin",
    firstName = "Camille",
    number = "4970123456784821",
    tier = "Premium",
    expirationDate = LocalDate.of(2029, 9, 30),
    spendingLimit = BigDecimal("3000"),
    spentAmount = BigDecimal("1140"),
    blocked = blocked,
    contactlessEnabled = true,
    onlinePaymentEnabled = true,
    foreignPaymentEnabled = false,
)
