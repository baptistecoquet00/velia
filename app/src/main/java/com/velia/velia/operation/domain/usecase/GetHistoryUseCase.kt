package com.velia.velia.operation.domain.usecase

import com.velia.velia.account.data.AccountRepository
import com.velia.velia.account.domain.model.AccountType
import com.velia.velia.operation.data.OperationRepository
import com.velia.velia.operation.domain.model.AccountOperations

class GetHistoryUseCase(
    private val accountRepository: AccountRepository,
    private val operationRepository: OperationRepository,
) {
    suspend operator fun invoke(userId: Int): Result<AccountOperations> {
        val accounts = accountRepository.getAccounts(userId).getOrElse { return Result.failure(it) }
        val account = accounts.firstOrNull { it.type == AccountType.CHECKING }
            ?: return Result.failure(IllegalStateException("Aucun compte courant"))
        return operationRepository.getOperations(account.id)
            .map { operations -> AccountOperations(account.id, operations.sortedByDescending { it.date }) }
    }
}
