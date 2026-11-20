package com.velia.velia.transfer.domain.model

import java.math.BigDecimal
import java.time.LocalDateTime

enum class TransferType { INSTANT, STANDARD, SCHEDULED }

data class Transfer(
    val id: Int,
    val fromAccountId: Int,
    val toUserId: Int,
    val beneficiaryName: String,
    val iban: String,
    val amount: BigDecimal,
    val reason: String,
    val type: TransferType,
    val date: LocalDateTime,
)

data class Beneficiary(val userId: Int, val lastName: String, val firstName: String, val iban: String)
