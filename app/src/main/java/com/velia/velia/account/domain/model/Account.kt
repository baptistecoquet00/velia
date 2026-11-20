package com.velia.velia.account.domain.model

import java.math.BigDecimal
import java.time.LocalDate

enum class AccountType { CHECKING, SAVINGS }

data class Account(
    val id: Int,
    val ownerId: Int,
    val label: String,
    val iban: String,
    val balance: BigDecimal,
    val openDate: LocalDate,
    val type: AccountType,
    val overdraftLimit: BigDecimal?,
)
