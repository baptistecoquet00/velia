package com.velia.velia.transfer

import com.velia.velia.account.data.AccountRepository
import com.velia.velia.account.domain.model.Account
import com.velia.velia.account.domain.model.AccountType
import com.velia.velia.transfer.data.TransferRepository
import com.velia.velia.transfer.domain.model.Beneficiary
import com.velia.velia.transfer.domain.model.NewTransfer
import com.velia.velia.transfer.domain.model.Transfer
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

object TransferFixtures {
    fun account(
        id: Int = 1,
        balance: String = "1000.00",
        overdraftLimit: String? = "500.00",
        type: AccountType = AccountType.CHECKING,
    ) = Account(
        id = id,
        ownerId = 1,
        label = "Compte courant",
        iban = "FR76 3000 6000 0112 3456 7890 189",
        balance = BigDecimal(balance),
        openDate = LocalDate.of(2020, 1, 1),
        type = type,
        overdraftLimit = overdraftLimit?.let(::BigDecimal),
    )

    val lucas = Beneficiary(2, "Bernard", "Lucas", "FR76 1027 8060 3100 0205 9034")
    val sarah = Beneficiary(3, "Dubois", "Sarah", "FR76 3000 4000 0312 3456 7812")
}

class FakeTransferRepository(
    var beneficiaries: Result<List<Beneficiary>> = Result.success(listOf(TransferFixtures.lucas, TransferFixtures.sarah)),
    var sendResult: (NewTransfer) -> Result<Transfer> = { request ->
        Result.success(
            Transfer(
                id = 99,
                fromAccountId = request.fromAccountId,
                toUserId = request.toUserId,
                beneficiaryName = "Lucas Bernard",
                iban = TransferFixtures.lucas.iban,
                amount = request.amount,
                reason = request.reason,
                type = request.type,
                date = LocalDateTime.of(2026, 10, 29, 14, 32),
            ),
        )
    },
) : TransferRepository {
    val sent = mutableListOf<NewTransfer>()

    override suspend fun getBeneficiaries(userId: Int): Result<List<Beneficiary>> = beneficiaries

    override suspend fun send(transfer: NewTransfer): Result<Transfer> {
        sent += transfer
        return sendResult(transfer)
    }

    override suspend fun getTransfer(id: Int): Result<Transfer> = Result.failure(NoSuchElementException())
}

class FakeAccountRepository(var accounts: Result<List<Account>>) : AccountRepository {
    override suspend fun getAccounts(userId: Int): Result<List<Account>> = accounts
}
