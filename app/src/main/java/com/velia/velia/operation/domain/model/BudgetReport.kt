package com.velia.velia.operation.domain.model

import java.math.BigDecimal
import java.time.YearMonth

data class BudgetReport(
    val month: YearMonth,
    val monthlyLimit: BigDecimal,
    val totalSpent: BigDecimal,
    val remaining: BigDecimal,
    val categories: List<CategorySpending>,
) {
    val isOverrun: Boolean get() = remaining.signum() < 0
}

data class CategorySpending(
    val category: String,
    val limit: BigDecimal,
    val spent: BigDecimal,
    val share: Int,
    val overrun: BigDecimal,
) {
    val isOverrun: Boolean get() = overrun.signum() > 0

    val progress: Float
        get() = when {
            limit.signum() > 0 -> (spent.toFloat() / limit.toFloat()).coerceIn(0f, 1f)
            spent.signum() > 0 -> 1f
            else -> 0f
        }
}
