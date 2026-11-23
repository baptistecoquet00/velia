package com.velia.velia.account.domain.usecase

import com.velia.velia.operation.data.OperationRepository
import com.velia.velia.operation.domain.model.Operation

class GetRecentOperationsUseCase(private val repository: OperationRepository) {
    suspend operator fun invoke(accountId: Int, limit: Int = RECENT_OPERATIONS): Result<List<Operation>> =
        repository.getOperations(accountId).map { operations ->
            operations.sortedByDescending { it.date }.take(limit)
        }

    companion object {
        const val RECENT_OPERATIONS = 3
    }
}
