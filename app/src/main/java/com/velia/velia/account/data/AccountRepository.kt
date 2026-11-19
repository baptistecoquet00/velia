package com.velia.velia.account.data

import com.velia.velia.account.domain.model.Account
import com.velia.velia.core.network.safeApiCall

interface AccountRepository {
    /** Comptes de l'utilisateur, compte courant en premier. */
    suspend fun getAccounts(userId: Int): Result<List<Account>>
}

class RemoteAccountRepository(private val api: AccountApi) : AccountRepository {
    override suspend fun getAccounts(userId: Int): Result<List<Account>> =
        safeApiCall { api.getAccounts(userId).map { it.toDomain() } }
}
