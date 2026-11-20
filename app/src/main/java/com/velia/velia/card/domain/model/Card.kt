package com.velia.velia.card.domain.model

import java.math.BigDecimal
import java.time.LocalDate

data class Card(
    val id: Int,
    val accountId: Int,
    val lastName: String,
    val firstName: String,
    val number: String,
    val tier: String,
    val expirationDate: LocalDate,
    val spendingLimit: BigDecimal,
    val spentAmount: BigDecimal,
    val blocked: Boolean,
    val contactlessEnabled: Boolean,
    val onlinePaymentEnabled: Boolean,
    val foreignPaymentEnabled: Boolean,
)
