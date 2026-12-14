package com.velia.velia.transfer.domain.usecase

import com.velia.velia.account.data.AccountRepository
import com.velia.velia.account.domain.model.Account
import com.velia.velia.account.domain.model.AccountType
import com.velia.velia.transfer.data.TransferRepository
import com.velia.velia.transfer.domain.model.Beneficiary
import com.velia.velia.transfer.domain.model.TransferException

data class TransferSource(val account: Account, val beneficiaries: List<Beneficiary>)

class LoadTransferFormUseCase(
    private val accountRepository: AccountRepository,
    private val transferRepository: TransferRepository,
) {
    suspend operator fun invoke(userId: Int): Result<TransferSource> {
        val accounts = accountRepository.getAccounts(userId).getOrElse { return Result.failure(it) }
        val account = accounts.firstOrNull { it.type == AccountType.CHECKING }
            ?: return Result.failure(TransferException.NoCheckingAccount())
        val beneficiaries = transferRepository.getBeneficiaries(userId).getOrElse { return Result.failure(it) }
        return Result.success(TransferSource(account, beneficiaries))
    }
}
