package com.velia.velia.operation

import com.velia.velia.operation.domain.usecase.ComputeMonthlySummaryUseCase
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.YearMonth

class ComputeMonthlySummaryUseCaseTest {
    private val compute = ComputeMonthlySummaryUseCase()

    @Test
    fun `sums expenses and income of the month and ignores transfers`() {
        val summary = compute(allOperations, OCTOBER)

        assertEquals(OCTOBER, summary.month)
        assertAmount("1862.40", summary.expenses)
        assertAmount("3120.00", summary.income)
    }

    @Test
    fun `only operations of the requested month are counted`() {
        val summary = compute(allOperations, YearMonth.of(2026, 9))

        assertAmount("636.59", summary.expenses)
        assertAmount("2850.00", summary.income)
    }

    @Test
    fun `empty month gives zero totals`() {
        val summary = compute(allOperations, YearMonth.of(2026, 8))

        assertAmount("0", summary.expenses)
        assertAmount("0", summary.income)
    }
}
