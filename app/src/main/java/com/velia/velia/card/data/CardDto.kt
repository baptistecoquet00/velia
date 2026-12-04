package com.velia.velia.card.data

import com.velia.velia.card.domain.model.Card
import com.velia.velia.card.domain.model.PaymentOption
import com.velia.velia.core.format.toLocalDate
import java.math.BigDecimal

data class CardDto(
    val id: Int,
    val accountId: Int,
    val lastName: String,
    val firstName: String,
    val number: String,
    val tier: String,
    val expirationDate: String,
    val spendingLimit: BigDecimal,
    val spentAmount: BigDecimal,
    val blocked: Boolean,
    val contactlessEnabled: Boolean,
    val onlinePaymentEnabled: Boolean,
    val foreignPaymentEnabled: Boolean,
)

data class CardCodeDto(val code: String)

data class CardPatchBody(
    val blocked: Boolean? = null,
    val spendingLimit: BigDecimal? = null,
    val contactlessEnabled: Boolean? = null,
    val onlinePaymentEnabled: Boolean? = null,
    val foreignPaymentEnabled: Boolean? = null,
) {
    companion object {
        fun blocked(blocked: Boolean) = CardPatchBody(blocked = blocked)

        fun paymentOption(option: PaymentOption, enabled: Boolean) = when (option) {
            PaymentOption.CONTACTLESS -> CardPatchBody(contactlessEnabled = enabled)
            PaymentOption.ONLINE -> CardPatchBody(onlinePaymentEnabled = enabled)
            PaymentOption.FOREIGN -> CardPatchBody(foreignPaymentEnabled = enabled)
        }
    }
}

fun CardDto.toDomain() = Card(
    id = id,
    accountId = accountId,
    lastName = lastName,
    firstName = firstName,
    number = number,
    tier = tier,
    expirationDate = expirationDate.toLocalDate(),
    spendingLimit = spendingLimit,
    spentAmount = spentAmount,
    blocked = blocked,
    contactlessEnabled = contactlessEnabled,
    onlinePaymentEnabled = onlinePaymentEnabled,
    foreignPaymentEnabled = foreignPaymentEnabled,
)
