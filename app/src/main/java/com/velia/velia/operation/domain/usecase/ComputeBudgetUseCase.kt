package com.velia.velia.operation.domain.usecase

import com.velia.velia.operation.domain.model.Budget
import com.velia.velia.operation.domain.model.BudgetReport
import com.velia.velia.operation.domain.model.CategorySpending
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth

class ComputeBudgetUseCase {
    operator fun invoke(budget: Budget, operations: List<Operation>, month: YearMonth): BudgetReport {
        val expenses = operations.filter { it.type == OperationType.EXPENSE && YearMonth.from(it.date) == month }
        val total = expenses.total()
        val categories = budget.categories.map { category ->
            val spent = expenses.filter { it.category.equals(category.category, ignoreCase = true) }.total()
            CategorySpending(
                category = category.category,
                limit = category.limit,
                spent = spent,
                share = spent.percentOf(total),
                overrun = (spent - category.limit).max(BigDecimal.ZERO),
            )
        }
        return BudgetReport(
            month = month,
            monthlyLimit = budget.monthlyLimit,
            totalSpent = total,
            remaining = budget.monthlyLimit - total,
            categories = categories,
        )
    }

    private fun List<Operation>.total(): BigDecimal =
        fold(BigDecimal.ZERO) { total, operation -> total + operation.amount }

    private fun BigDecimal.percentOf(total: BigDecimal): Int =
        if (total.signum() == 0) 0
        else multiply(BigDecimal(100)).divide(total, 0, RoundingMode.HALF_UP).toInt()
}
