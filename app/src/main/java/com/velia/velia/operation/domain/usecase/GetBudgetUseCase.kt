package com.velia.velia.operation.domain.usecase

import com.velia.velia.operation.data.OperationRepository
import com.velia.velia.operation.domain.model.BudgetData

class GetBudgetUseCase(
    private val operationRepository: OperationRepository,
    private val getHistory: GetHistoryUseCase,
) {
    suspend operator fun invoke(userId: Int): Result<BudgetData> {
        val budget = operationRepository.getBudget(userId).getOrElse { return Result.failure(it) }
        return getHistory(userId).map { BudgetData(budget, it.operations) }
    }
}
