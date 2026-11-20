package com.velia.velia.operation.domain.model

import java.math.BigDecimal
import java.time.YearMonth

data class Budget(
    val month: YearMonth,
    val monthlyLimit: BigDecimal,
    val categories: List<BudgetCategory>,
)

data class BudgetCategory(val category: String, val limit: BigDecimal)
