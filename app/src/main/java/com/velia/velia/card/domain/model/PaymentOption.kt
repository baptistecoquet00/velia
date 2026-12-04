package com.velia.velia.card.domain.model

import java.math.RoundingMode

enum class PaymentOption { CONTACTLESS, ONLINE, FOREIGN }

val Card.paymentOptionsEditable: Boolean get() = !blocked

fun Card.isEnabled(option: PaymentOption): Boolean = when (option) {
    PaymentOption.CONTACTLESS -> contactlessEnabled
    PaymentOption.ONLINE -> onlinePaymentEnabled
    PaymentOption.FOREIGN -> foreignPaymentEnabled
}

fun Card.withPaymentOption(option: PaymentOption, enabled: Boolean): Card = when (option) {
    PaymentOption.CONTACTLESS -> copy(contactlessEnabled = enabled)
    PaymentOption.ONLINE -> copy(onlinePaymentEnabled = enabled)
    PaymentOption.FOREIGN -> copy(foreignPaymentEnabled = enabled)
}

val Card.usageRatio: Float
    get() = if (spendingLimit.signum() <= 0) 0f
    else spentAmount.divide(spendingLimit, 4, RoundingMode.HALF_UP).toFloat().coerceIn(0f, 1f)
