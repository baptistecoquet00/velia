package com.velia.velia.operation.ui.component

import com.velia.velia.operation.domain.model.AccountOperations
import com.velia.velia.operation.domain.model.Budget
import com.velia.velia.operation.domain.model.BudgetCategory
import com.velia.velia.operation.domain.model.BudgetData
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationType
import com.velia.velia.operation.domain.stateflow.BudgetState
import com.velia.velia.operation.domain.stateflow.HistoryState
import com.velia.velia.operation.domain.stateflow.mutableBudgetStateFlow
import com.velia.velia.operation.domain.stateflow.mutableHistoryStateFlow
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

internal object OperationPreviewData {
    const val ACCOUNT_ID = 1
    val today: LocalDate = LocalDate.of(2026, 10, 29)

    private var nextId = 0

    private fun operation(
        name: String,
        category: String,
        label: String,
        amount: String,
        type: OperationType,
        daysAgo: Long,
        hour: Int,
        from: Int? = if (type == OperationType.INCOME) null else ACCOUNT_ID,
        to: Int? = if (type == OperationType.INCOME) ACCOUNT_ID else null,
    ) = Operation(
        id = ++nextId,
        fromAccountId = from,
        toAccountId = to,
        name = name,
        category = category,
        label = label,
        amount = BigDecimal(amount),
        type = type,
        date = today.minusDays(daysAgo).atTime(hour, 0),
    )

    val operations: List<Operation> = listOf(
        operation("Monoprix", "Courses", "Carte •4821", "42.18", OperationType.EXPENSE, 0, 12),
        operation("Lucas Bernard", "Virement", "Virement envoyé", "150.00", OperationType.TRANSFER, 0, 9, to = 4),
        operation("Salaire Octobre", "Salaire", "Virement reçu", "2850.00", OperationType.INCOME, 1, 8),
        operation("EDF", "Logement", "Prélèvement · Énergie", "68.40", OperationType.EXPENSE, 1, 6),
        operation("Foncia", "Logement", "Prélèvement · Loyer", "581.60", OperationType.EXPENSE, 2, 18),
        operation("Carrefour Market", "Courses", "Carte •4821", "477.82", OperationType.EXPENSE, 2, 17),
        operation("Fnac", "Loisirs", "Carte •4821", "412.40", OperationType.EXPENSE, 2, 15),
        operation("SNCF Connect", "Transport", "Carte •4821", "280.00", OperationType.EXPENSE, 2, 13),
        operation("CPAM Paris", "Remboursement", "Virement reçu", "270.00", OperationType.INCOME, 2, 9),
    )

    val budget = Budget(
        month = YearMonth.from(today),
        monthlyLimit = BigDecimal("2500"),
        categories = listOf(
            BudgetCategory("Logement", BigDecimal("700")),
            BudgetCategory("Courses", BigDecimal("600")),
            BudgetCategory("Loisirs", BigDecimal("400")),
            BudgetCategory("Transport", BigDecimal("350")),
        ),
    )

    fun history(query: String = ""): HistoryState = mutableHistoryStateFlow(today = today).apply {
        setOperations(AccountOperations(ACCOUNT_ID, operations))
        updateQuery(query)
    }.history.value

    fun emptyHistory(): HistoryState = mutableHistoryStateFlow(today = today).history.value

    fun budgetState(): BudgetState = mutableBudgetStateFlow(YearMonth.from(today)).apply {
        setData(BudgetData(this@OperationPreviewData.budget, operations))
    }.budget.value
}
