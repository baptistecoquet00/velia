package com.velia.velia.operation.domain.model

import java.math.BigDecimal
import java.time.LocalDateTime

enum class OperationType { DEPENSE, REVENU, VIREMENT }

data class Operation(
    val id: Int,
    val fromAccountId: Int?,
    val toAccountId: Int?,
    val nom: String,        // "Monoprix"
    val categorie: String,  // "Courses"
    val libelle: String,    // "Carte •4821"
    val montant: BigDecimal, // toujours positif ; le sens se lit avec signedFor()
    val type: OperationType,
    val date: LocalDateTime,
) {
    /** Montant signé du point de vue du compte consulté : négatif si l'argent sort. */
    fun signedFor(accountId: Int): BigDecimal = when {
        type == OperationType.DEPENSE -> montant.negate()
        type == OperationType.REVENU -> montant
        fromAccountId == accountId -> montant.negate()
        else -> montant
    }
}
