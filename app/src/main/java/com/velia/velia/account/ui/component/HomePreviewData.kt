package com.velia.velia.account.ui.component

import com.velia.velia.account.domain.model.Account
import com.velia.velia.account.domain.model.AccountType
import com.velia.velia.account.domain.model.Home
import com.velia.velia.core.session.Session
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationType
import java.math.BigDecimal
import java.time.LocalDate

internal val PreviewToday: LocalDate = LocalDate.of(2026, 10, 29)

internal val PreviewSession = Session(userId = 1, firstName = "Camille", lastName = "Martin")

internal val PreviewAccounts = listOf(
    Account(1, 1, "Compte courant", "FR76 3000 6000 0112 3456 7890 4821", BigDecimal("12480.35"), LocalDate.of(2019, 3, 4), AccountType.CHECKING, BigDecimal("500")),
    Account(2, 1, "Livret A", "FR76 3000 6000 0198 7654 3210 1122", BigDecimal("8200.00"), LocalDate.of(2020, 6, 1), AccountType.SAVINGS, null),
    Account(3, 1, "Compte joint", "FR76 3000 6000 0155 5555 5555 3344", BigDecimal("1935.60"), LocalDate.of(2021, 9, 12), AccountType.CHECKING, BigDecimal("300")),
)

internal val PreviewOperations = listOf(
    Operation(10, 1, null, "Monoprix", "Courses", "Carte •4821", BigDecimal("42.18"), OperationType.EXPENSE, PreviewToday.atTime(12, 40)),
    Operation(9, null, 1, "Salaire Octobre", "Salaire", "Virement reçu", BigDecimal("2850.00"), OperationType.INCOME, PreviewToday.minusDays(1).atTime(8, 0)),
    Operation(8, 1, null, "Uber", "Transport", "Carte •4821", BigDecimal("14.90"), OperationType.EXPENSE, PreviewToday.minusDays(2).atTime(22, 15)),
)

internal val PreviewHome = Home(
    session = PreviewSession,
    accounts = PreviewAccounts,
    mainAccount = PreviewAccounts.first(),
    recentOperations = PreviewOperations,
)
