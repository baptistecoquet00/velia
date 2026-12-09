package com.velia.velia.operation

import com.velia.velia.operation.domain.model.AccountOperations
import com.velia.velia.operation.domain.model.OperationFilter
import com.velia.velia.operation.domain.model.OperationType
import com.velia.velia.operation.domain.stateflow.mutableHistoryStateFlow
import com.velia.velia.operation.domain.usecase.GroupOperationsByDayUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class HistoryStateFlowTest {

    @Test
    fun `operations are grouped by day with relative labels`() {
        val ops = listOf(
            operation(1, "A", "Courses", "Carte", "1", OperationType.EXPENSE, LocalDateTime.of(2026, 10, 27, 10, 0)),
            operation(2, "B", "Courses", "Carte", "1", OperationType.EXPENSE, LocalDateTime.of(2026, 10, 29, 9, 0)),
            operation(3, "C", "Courses", "Carte", "1", OperationType.EXPENSE, LocalDateTime.of(2026, 10, 28, 9, 0)),
            operation(4, "D", "Courses", "Carte", "1", OperationType.EXPENSE, LocalDateTime.of(2026, 10, 29, 18, 0)),
        )

        val groups = GroupOperationsByDayUseCase()(ops, TODAY)

        assertEquals(listOf("Aujourd'hui", "Hier", "27 oct."), groups.map { it.label })
        assertEquals(listOf("D", "B"), groups[0].operations.map { it.name })
        assertEquals(listOf("C"), groups[1].operations.map { it.name })
    }

    @Test
    fun `state exposes groups and current month summary`() {
        val stateFlow = mutableHistoryStateFlow(today = TODAY)
        stateFlow.setOperations(AccountOperations(ACCOUNT_ID, allOperations))

        val state = stateFlow.asHistoryStateFlow().history.value
        assertEquals(ACCOUNT_ID, state.accountId)
        assertEquals(OCTOBER, state.summary.month)
        assertAmount("1862.40", state.summary.expenses)
        assertAmount("3120.00", state.summary.income)
        assertEquals("Aujourd'hui", state.groups.first().label)
        assertEquals(allOperations.size, state.groups.sumOf { it.operations.size })
    }

    @Test
    fun `query and filter update the grouped list but not the summary`() {
        val stateFlow = mutableHistoryStateFlow(today = TODAY)
        stateFlow.setOperations(AccountOperations(ACCOUNT_ID, allOperations))

        stateFlow.selectFilter(OperationFilter.EXPENSES)
        stateFlow.updateQuery("énergie")
        val state = stateFlow.history.value

        assertEquals(OperationFilter.EXPENSES, state.filter)
        assertEquals("énergie", state.query)
        assertEquals(listOf("Hier"), state.groups.map { it.label })
        assertEquals(listOf("EDF"), state.groups.single().operations.map { it.name })
        assertAmount("1862.40", state.summary.expenses)

        stateFlow.updateQuery("introuvable")
        assertTrue(stateFlow.history.value.isEmpty)
    }
}
