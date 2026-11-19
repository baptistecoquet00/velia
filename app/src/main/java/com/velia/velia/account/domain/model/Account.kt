package com.velia.velia.account.domain.model

import java.math.BigDecimal
import java.time.LocalDate

enum class TypeAccount { COURANT, EPARGNE }

/** Le code secret n'est jamais renvoyé par l'API : il ne sert qu'à la connexion. */
data class Account(
    val id: Int,
    val ownerId: Int,
    val libelle: String,               // "Compte courant", "Livret A", "Compte joint"
    val iban: String,
    val soldeTotal: BigDecimal,
    val openDate: LocalDate,
    val type: TypeAccount,
    val decouvertAutorise: BigDecimal?, // seulement si COURANT
)
