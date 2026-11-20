package com.velia.velia.operation.data

import com.velia.velia.operation.domain.model.Budget
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationType

interface OperationRepository {
    suspend fun getOperations(accountId: Int, type: OperationType? = null, query: String? = null): Result<List<Operation>>
    suspend fun getBudget(userId: Int): Result<Budget>
}
