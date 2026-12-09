package com.velia.velia.operation.domain.model

import java.math.BigDecimal
import java.time.YearMonth

data class MonthlySummary(
    val month: YearMonth,
    val expenses: BigDecimal,
    val income: BigDecimal,
)
