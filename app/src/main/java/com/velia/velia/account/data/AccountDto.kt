package com.velia.velia.account.data

import com.velia.velia.account.domain.model.Account
import com.velia.velia.account.domain.model.TypeAccount
import com.velia.velia.core.format.toLocalDate
import java.math.BigDecimal

data class AccountDto(
    val id: Int,
    val ownerId: Int,
    val libelle: String,
    val iban: String,
    val soldeTotal: BigDecimal,
    val openDate: String,
    val type: String,
    val decouvertAutorise: BigDecimal?,
)

fun AccountDto.toDomain() = Account(
    id = id,
    ownerId = ownerId,
    libelle = libelle,
    iban = iban,
    soldeTotal = soldeTotal,
    openDate = openDate.toLocalDate(),
    type = TypeAccount.valueOf(type),
    decouvertAutorise = decouvertAutorise,
)
