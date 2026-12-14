package com.velia.velia.transfer

import com.velia.velia.account.domain.model.AccountType
import com.velia.velia.transfer.domain.model.TransferException
import com.velia.velia.transfer.domain.usecase.LoadTransferFormUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoadTransferFormUseCaseTest {

    @Test
    fun `picks first checking account and beneficiaries`() = runTest {
        val accounts = FakeAccountRepository(
            Result.success(
                listOf(
                    TransferFixtures.account(id = 7, type = AccountType.SAVINGS, overdraftLimit = null),
                    TransferFixtures.account(id = 1),
                    TransferFixtures.account(id = 3),
                ),
            ),
        )
        val result = LoadTransferFormUseCase(accounts, FakeTransferRepository())(userId = 1).getOrThrow()

        assertEquals(1, result.account.id)
        assertEquals(listOf(TransferFixtures.lucas, TransferFixtures.sarah), result.beneficiaries)
    }

    @Test
    fun `fails without checking account`() = runTest {
        val accounts = FakeAccountRepository(Result.success(listOf(TransferFixtures.account(type = AccountType.SAVINGS))))
        val result = LoadTransferFormUseCase(accounts, FakeTransferRepository())(userId = 1)

        assertTrue(result.exceptionOrNull() is TransferException.NoCheckingAccount)
    }
}
