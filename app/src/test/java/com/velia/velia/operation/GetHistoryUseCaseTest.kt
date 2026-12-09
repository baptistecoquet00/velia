package com.velia.velia.operation

import com.velia.velia.account.data.AccountRepository
import com.velia.velia.account.domain.model.Account
import com.velia.velia.account.domain.model.AccountType
import com.velia.velia.operation.data.OperationRepository
import com.velia.velia.operation.domain.model.Budget
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationType
import com.velia.velia.operation.domain.usecase.GetBudgetUseCase
import com.velia.velia.operation.domain.usecase.GetHistoryUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class GetHistoryUseCaseTest {

    private fun account(id: Int, type: AccountType) =
        Account(id, 1, "Compte", "FR76", BigDecimal.ZERO, LocalDate.of(2020, 1, 1), type, null)

    private class FakeAccountRepository(private val result: Result<List<Account>>) : AccountRepository {
        override suspend fun getAccounts(userId: Int) = result
    }

    private class FakeOperationRepository : OperationRepository {
        var requestedAccountId: Int? = null
        override suspend fun getOperations(accountId: Int, type: OperationType?, query: String?): Result<List<Operation>> {
            requestedAccountId = accountId
            return Result.success(octoberOperations.reversed())
        }
        override suspend fun getBudget(userId: Int): Result<Budget> = Result.success(budget)
    }

    @Test
    fun `loads operations of the first checking account sorted by date`() = runTest {
        val operations = FakeOperationRepository()
        val useCase = GetHistoryUseCase(
            FakeAccountRepository(Result.success(listOf(account(2, AccountType.SAVINGS), account(7, AccountType.CHECKING), account(9, AccountType.CHECKING)))),
            operations,
        )

        val result = useCase(1).getOrThrow()

        assertEquals(7, operations.requestedAccountId)
        assertEquals(7, result.accountId)
        assertEquals(octoberOperations.sortedByDescending { it.date }, result.operations)
    }

    @Test
    fun `fails without checking account or when accounts fail`() = runTest {
        val noChecking = GetHistoryUseCase(FakeAccountRepository(Result.success(listOf(account(2, AccountType.SAVINGS)))), FakeOperationRepository())
        val failing = GetHistoryUseCase(FakeAccountRepository(Result.failure(IllegalStateException("Serveur injoignable"))), FakeOperationRepository())

        assertTrue(noChecking(1).isFailure)
        assertEquals("Serveur injoignable", failing(1).exceptionOrNull()?.message)
    }

    @Test
    fun `budget use case combines budget and operations`() = runTest {
        val repository = FakeOperationRepository()
        val getBudget = GetBudgetUseCase(
            repository,
            GetHistoryUseCase(FakeAccountRepository(Result.success(listOf(account(1, AccountType.CHECKING)))), repository),
        )

        val data = getBudget(1).getOrThrow()

        assertEquals(budget, data.budget)
        assertEquals(octoberOperations.size, data.operations.size)
    }
}
