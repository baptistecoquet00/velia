package com.velia.velia.account.data

import com.velia.velia.account.domain.model.Account

interface AccountRepository {
    suspend fun getAccounts(userId: Int): Result<List<Account>>
}
