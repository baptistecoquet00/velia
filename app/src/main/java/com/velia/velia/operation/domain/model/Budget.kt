package com.velia.velia.operation.domain.model

import java.math.BigDecimal
import java.time.YearMonth

data class Budget(
    val mois: YearMonth,
    val plafondMensuel: BigDecimal,
    val categories: List<BudgetCategory>,
)

data class BudgetCategory(val categorie: String, val plafond: BigDecimal)
