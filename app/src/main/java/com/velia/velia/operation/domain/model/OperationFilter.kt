package com.velia.velia.operation.domain.model

enum class OperationFilter(val type: OperationType?) {
    ALL(null),
    EXPENSES(OperationType.EXPENSE),
    INCOME(OperationType.INCOME),
    TRANSFERS(OperationType.TRANSFER),
}
