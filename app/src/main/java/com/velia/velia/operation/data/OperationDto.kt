package com.velia.velia.operation.data

import com.velia.velia.core.format.toLocalDateTime
import com.velia.velia.operation.domain.model.Budget
import com.velia.velia.operation.domain.model.BudgetCategory
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationType
import java.math.BigDecimal
import java.time.YearMonth

data class OperationDto(
    val id: Int,
    val fromAccountId: Int?,
    val toAccountId: Int?,
    val name: String,
    val category: String,
    val label: String,
    val amount: BigDecimal,
    val type: String,
    val date: String,
)

fun OperationDto.toDomain() = Operation(
    id = id,
    fromAccountId = fromAccountId,
    toAccountId = toAccountId,
    name = name,
    category = category,
    label = label,
    amount = amount,
    type = OperationType.valueOf(type),
    date = date.toLocalDateTime(),
)

data class BudgetDto(val month: String, val monthlyLimit: BigDecimal, val categories: List<BudgetCategoryDto>)
data class BudgetCategoryDto(val category: String, val limit: BigDecimal)

fun BudgetDto.toDomain() = Budget(
    month = YearMonth.parse(month),
    monthlyLimit = monthlyLimit,
    categories = categories.map { BudgetCategory(it.category, it.limit) },
)
