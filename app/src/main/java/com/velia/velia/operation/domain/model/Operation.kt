package com.velia.velia.operation.domain.model

import java.math.BigDecimal
import java.time.LocalDateTime

enum class OperationType { EXPENSE, INCOME, TRANSFER }

data class Operation(
    val id: Int,
    val fromAccountId: Int?,
    val toAccountId: Int?,
    val name: String,
    val category: String,
    val label: String,
    val amount: BigDecimal,
    val type: OperationType,
    val date: LocalDateTime,
) {
    fun signedFor(accountId: Int): BigDecimal = when {
        type == OperationType.EXPENSE -> amount.negate()
        type == OperationType.INCOME -> amount
        fromAccountId == accountId -> amount.negate()
        else -> amount
    }
}
