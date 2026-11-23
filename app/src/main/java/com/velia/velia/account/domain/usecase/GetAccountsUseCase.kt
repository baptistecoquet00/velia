package com.velia.velia.account.domain.usecase

import com.velia.velia.account.data.AccountRepository
import com.velia.velia.account.domain.model.Account

class GetAccountsUseCase(private val repository: AccountRepository) {
    suspend operator fun invoke(userId: Int): Result<List<Account>> = repository.getAccounts(userId)
}
