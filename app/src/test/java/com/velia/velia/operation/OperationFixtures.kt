package com.velia.velia.operation

import com.velia.velia.operation.domain.model.Budget
import com.velia.velia.operation.domain.model.BudgetCategory
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationType
import org.junit.Assert.assertEquals
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

const val ACCOUNT_ID = 1
val TODAY: LocalDate = LocalDate.of(2026, 10, 29)
val OCTOBER: YearMonth = YearMonth.of(2026, 10)

fun operation(
    id: Int,
    name: String,
    category: String,
    label: String,
    amount: String,
    type: OperationType,
    date: LocalDateTime,
    from: Int? = if (type == OperationType.INCOME) null else ACCOUNT_ID,
    to: Int? = if (type == OperationType.INCOME) ACCOUNT_ID else null,
) = Operation(id, from, to, name, category, label, BigDecimal(amount), type, date)

val octoberOperations: List<Operation> = listOf(
    operation(1, "Monoprix", "Courses", "Carte •4821", "42.18", OperationType.EXPENSE, TODAY.atTime(12, 47)),
    operation(2, "Lucas Bernard", "Virement", "Virement envoyé", "150.00", OperationType.TRANSFER, TODAY.atTime(9, 12), to = 4),
    operation(3, "Salaire Octobre", "Salaire", "Virement reçu", "2850.00", OperationType.INCOME, TODAY.minusDays(1).atTime(8, 30)),
    operation(4, "EDF", "Logement", "Prélèvement · Énergie", "68.40", OperationType.EXPENSE, TODAY.minusDays(1).atTime(6, 15)),
    operation(5, "Foncia", "Logement", "Prélèvement · Loyer", "581.60", OperationType.EXPENSE, TODAY.minusDays(2).atTime(7, 0)),
    operation(6, "Carrefour Market", "Courses", "Carte •4821", "477.82", OperationType.EXPENSE, TODAY.minusDays(2).atTime(18, 22)),
    operation(7, "Cinéma UGC", "Loisirs", "Carte •4821", "412.40", OperationType.EXPENSE, TODAY.minusDays(2).atTime(20, 45)),
    operation(8, "SNCF Connect", "Transport", "Carte •4821", "280.00", OperationType.EXPENSE, TODAY.minusDays(5).atTime(13, 37)),
    operation(9, "CPAM Paris", "Remboursement", "Virement reçu", "270.00", OperationType.INCOME, TODAY.minusDays(6).atTime(9, 0)),
)

val septemberOperations: List<Operation> = listOf(
    operation(20, "Foncia", "Logement", "Prélèvement · Loyer", "581.60", OperationType.EXPENSE, LocalDateTime.of(2026, 9, 2, 7, 0)),
    operation(21, "Amazon", "Loisirs", "Carte •4821", "54.99", OperationType.EXPENSE, LocalDateTime.of(2026, 9, 18, 22, 4)),
    operation(22, "Salaire Septembre", "Salaire", "Virement reçu", "2850.00", OperationType.INCOME, LocalDateTime.of(2026, 9, 28, 8, 30)),
)

val allOperations: List<Operation> = (octoberOperations + septemberOperations).sortedByDescending { it.date }

val budget = Budget(
    month = OCTOBER,
    monthlyLimit = BigDecimal("2500"),
    categories = listOf(
        BudgetCategory("Logement", BigDecimal("700")),
        BudgetCategory("Courses", BigDecimal("600")),
        BudgetCategory("Loisirs", BigDecimal("400")),
        BudgetCategory("Transport", BigDecimal("350")),
    ),
)

fun assertAmount(expected: String, actual: BigDecimal) {
    assertEquals("expected $expected but was $actual", 0, BigDecimal(expected).compareTo(actual))
}
