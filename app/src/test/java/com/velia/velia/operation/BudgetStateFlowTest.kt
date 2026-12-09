package com.velia.velia.operation

import com.velia.velia.operation.domain.model.BudgetData
import com.velia.velia.operation.domain.stateflow.mutableBudgetStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class BudgetStateFlowTest {

    @Test
    fun `starts on current month and cannot go past it`() {
        val stateFlow = mutableBudgetStateFlow(OCTOBER)
        stateFlow.setData(BudgetData(budget, allOperations))

        assertEquals(OCTOBER, stateFlow.budget.value.month)
        assertFalse(stateFlow.budget.value.canGoNext)

        stateFlow.nextMonth()

        assertEquals(OCTOBER, stateFlow.budget.value.month)
        assertAmount("637.60", stateFlow.budget.value.report!!.remaining)
    }

    @Test
    fun `previous then next month recomputes the report`() {
        val stateFlow = mutableBudgetStateFlow(OCTOBER)
        stateFlow.setData(BudgetData(budget, allOperations))

        stateFlow.previousMonth()
        val september = stateFlow.asBudgetStateFlow().budget.value
        assertEquals(YearMonth.of(2026, 9), september.month)
        assertTrue(september.canGoNext)
        assertEquals(YearMonth.of(2026, 9), september.report!!.month)
        assertAmount("636.59", september.report!!.totalSpent)

        stateFlow.previousMonth()
        stateFlow.nextMonth()
        stateFlow.nextMonth()
        stateFlow.nextMonth()

        assertEquals(OCTOBER, stateFlow.budget.value.month)
        assertAmount("1862.40", stateFlow.budget.value.report!!.totalSpent)
    }

    @Test
    fun `no report before data is loaded`() {
        val stateFlow = mutableBudgetStateFlow(OCTOBER)
        stateFlow.previousMonth()

        assertNull(stateFlow.budget.value.report)
        assertEquals(YearMonth.of(2026, 9), stateFlow.budget.value.month)
    }
}
