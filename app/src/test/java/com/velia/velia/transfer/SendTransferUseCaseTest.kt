package com.velia.velia.transfer

import com.velia.velia.core.network.ApiException
import com.velia.velia.transfer.domain.model.NewTransfer
import com.velia.velia.transfer.domain.model.TransferException
import com.velia.velia.transfer.domain.model.TransferForm
import com.velia.velia.transfer.domain.model.TransferType
import com.velia.velia.transfer.domain.usecase.SendTransferUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class SendTransferUseCaseTest {

    private val validForm = TransferForm(
        account = TransferFixtures.account(),
        beneficiaries = listOf(TransferFixtures.lucas),
        beneficiary = TransferFixtures.lucas,
        amountInput = "150,00",
        reason = "  Restaurant samedi ",
        instant = true,
    )

    @Test
    fun `sends instant transfer and returns it`() = runTest {
        val repository = FakeTransferRepository()
        val result = SendTransferUseCase(repository)(validForm, "123456")

        assertTrue(result.isSuccess)
        assertEquals(99, result.getOrThrow().id)
        assertEquals(
            listOf(NewTransfer(fromAccountId = 1, toUserId = 2, amount = BigDecimal("150.00"), reason = "Restaurant samedi", type = TransferType.INSTANT)),
            repository.sent,
        )
    }

    @Test
    fun `sends standard transfer when instant is off`() = runTest {
        val repository = FakeTransferRepository()
        SendTransferUseCase(repository)(validForm.copy(instant = false), "123456")
        assertEquals(TransferType.STANDARD, repository.sent.single().type)
    }

    @Test
    fun `propagates server failure`() = runTest {
        val repository = FakeTransferRepository(sendResult = { Result.failure(ApiException(422, "Solde insuffisant")) })
        val result = SendTransferUseCase(repository)(validForm, "123456")

        val error = result.exceptionOrNull()
        assertTrue(error is ApiException)
        assertEquals(422, (error as ApiException).code)
        assertEquals("Solde insuffisant", error.message)
    }

    @Test
    fun `rejects secret code without six digits`() = runTest {
        val repository = FakeTransferRepository()
        val useCase = SendTransferUseCase(repository)

        assertTrue(useCase(validForm, "12345").exceptionOrNull() is TransferException.InvalidSecretCode)
        assertTrue(useCase(validForm, "12a456").exceptionOrNull() is TransferException.InvalidSecretCode)
        assertTrue(repository.sent.isEmpty())
    }

    @Test
    fun `rejects invalid form without calling server`() = runTest {
        val repository = FakeTransferRepository()
        val result = SendTransferUseCase(repository)(validForm.copy(amountInput = "5000"), "123456")

        val error = result.exceptionOrNull()
        assertTrue(error is TransferException.InvalidForm)
        assertEquals(TransferForm.ERROR_INSUFFICIENT_FUNDS, error?.message)
        assertTrue(repository.sent.isEmpty())
    }
}
