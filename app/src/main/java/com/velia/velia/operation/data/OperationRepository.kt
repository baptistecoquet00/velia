package com.velia.velia.operation.data

import com.velia.velia.core.network.safeApiCall
import com.velia.velia.operation.domain.model.Budget
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationType

interface OperationRepository {
    /** Opérations du compte, de la plus récente à la plus ancienne. */
    suspend fun getOperations(accountId: Int, type: OperationType? = null, query: String? = null): Result<List<Operation>>
    suspend fun getBudget(userId: Int): Result<Budget>
}

class RemoteOperationRepository(private val api: OperationApi) : OperationRepository {
    override suspend fun getOperations(accountId: Int, type: OperationType?, query: String?): Result<List<Operation>> =
        safeApiCall { api.getOperations(accountId, type?.name, query?.takeIf { it.isNotBlank() }).map { it.toDomain() } }

    override suspend fun getBudget(userId: Int): Result<Budget> =
        safeApiCall { api.getBudget(userId).toDomain() }
}
