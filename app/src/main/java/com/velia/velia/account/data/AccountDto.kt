package com.velia.velia.account.data

import com.velia.velia.account.domain.model.Account
import com.velia.velia.account.domain.model.AccountType
import com.velia.velia.core.format.toLocalDate
import java.math.BigDecimal

data class AccountDto(
    val id: Int,
    val ownerId: Int,
    val label: String,
    val iban: String,
    val balance: BigDecimal,
    val openDate: String,
    val type: String,
    val overdraftLimit: BigDecimal?,
)

fun AccountDto.toDomain() = Account(
    id = id,
    ownerId = ownerId,
    label = label,
    iban = iban,
    balance = balance,
    openDate = openDate.toLocalDate(),
    type = AccountType.valueOf(type),
    overdraftLimit = overdraftLimit,
)
