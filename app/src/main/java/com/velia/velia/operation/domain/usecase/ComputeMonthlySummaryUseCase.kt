package com.velia.velia.operation.domain.usecase

import com.velia.velia.operation.domain.model.MonthlySummary
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationType
import java.math.BigDecimal
import java.time.YearMonth

class ComputeMonthlySummaryUseCase {
    operator fun invoke(operations: List<Operation>, month: YearMonth): MonthlySummary {
        val inMonth = operations.filter { YearMonth.from(it.date) == month }
        return MonthlySummary(
            month = month,
            expenses = inMonth.total(OperationType.EXPENSE),
            income = inMonth.total(OperationType.INCOME),
        )
    }

    private fun List<Operation>.total(type: OperationType): BigDecimal =
        filter { it.type == type }.fold(BigDecimal.ZERO) { total, operation -> total + operation.amount }
}
