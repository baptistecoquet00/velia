package com.velia.velia.account

import com.velia.velia.account.data.AccountRepository
import com.velia.velia.account.domain.model.Account
import com.velia.velia.account.domain.model.AccountType
import com.velia.velia.operation.data.OperationRepository
import com.velia.velia.operation.domain.model.Budget
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationType
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

class FakeAccountRepository(var result: Result<List<Account>>) : AccountRepository {
    val requestedUserIds = mutableListOf<Int>()

    override suspend fun getAccounts(userId: Int): Result<List<Account>> {
        requestedUserIds += userId
        return result
    }
}

class FakeOperationRepository(var result: Result<List<Operation>>) : OperationRepository {
    val requestedAccountIds = mutableListOf<Int>()

    override suspend fun getOperations(accountId: Int, type: OperationType?, query: String?): Result<List<Operation>> {
        requestedAccountIds += accountId
        return result
    }

    override suspend fun getBudget(userId: Int): Result<Budget> = Result.failure(UnsupportedOperationException())
}

fun account(id: Int, type: AccountType, label: String = "Compte $id") = Account(
    id = id,
    ownerId = 1,
    label = label,
    iban = "FR76 3000 6000 0000 0000 0000 ${1000 + id}",
    balance = BigDecimal("100.00"),
    openDate = LocalDate.of(2020, 1, 1),
    type = type,
    overdraftLimit = null,
)

fun operation(id: Int, date: LocalDateTime, type: OperationType = OperationType.EXPENSE) = Operation(
    id = id,
    fromAccountId = 1,
    toAccountId = null,
    name = "Opération $id",
    category = "Courses",
    label = "Carte •4821",
    amount = BigDecimal("10.00"),
    type = type,
    date = date,
)
