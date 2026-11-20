package com.velia.velia.operation.domain.model

import java.math.BigDecimal
import java.time.LocalDateTime

enum class OperationType { DEPENSE, REVENU, VIREMENT }

data class Operation(
    val id: Int,
    val fromAccountId: Int?,
    val toAccountId: Int?,
    val nom: String,
    val categorie: String,
    val libelle: String,
    val montant: BigDecimal,
    val type: OperationType,
    val date: LocalDateTime,
) {
    fun signedFor(accountId: Int): BigDecimal = when {
        type == OperationType.DEPENSE -> montant.negate()
        type == OperationType.REVENU -> montant
        fromAccountId == accountId -> montant.negate()
        else -> montant
    }
}
