package com.velia.velia.account.domain.model

import java.math.BigDecimal
import java.time.LocalDate

enum class TypeAccount { COURANT, EPARGNE }

data class Account(
    val id: Int,
    val ownerId: Int,
    val libelle: String,
    val iban: String,
    val soldeTotal: BigDecimal,
    val openDate: LocalDate,
    val type: TypeAccount,
    val decouvertAutorise: BigDecimal?,
)
