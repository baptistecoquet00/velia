package com.velia.velia.operation.domain.model

data class AccountOperations(val accountId: Int, val operations: List<Operation>)

data class BudgetData(val budget: Budget, val operations: List<Operation>)
