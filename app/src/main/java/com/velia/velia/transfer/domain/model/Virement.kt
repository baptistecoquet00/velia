package com.velia.velia.transfer.domain.model

import java.math.BigDecimal
import java.time.LocalDateTime

enum class TypeVirement { INSTANTANE, CLASSIQUE, DIFFERE }

data class Virement(
    val id: Int,
    val fromAccountId: Int,
    val toUserId: Int,
    val beneficiaireNom: String,
    val iban: String,
    val montant: BigDecimal,
    val motif: String,
    val type: TypeVirement,
    val date: LocalDateTime,
)

/** Destinataire possible d'un virement (un autre client Velia). */
data class Beneficiaire(val userId: Int, val nom: String, val prenom: String, val iban: String)
