package com.velia.velia.operation

import com.velia.velia.operation.domain.usecase.ComputeBudgetUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class ComputeBudgetUseCaseTest {
    private val compute = ComputeBudgetUseCase()

    @Test
    fun `computes spent amount and share of each category`() {
        val report = compute(budget, allOperations, OCTOBER)

        assertEquals(listOf("Logement", "Courses", "Loisirs", "Transport"), report.categories.map { it.category })
        assertAmount("650.00", report.categories[0].spent)
        assertAmount("520.00", report.categories[1].spent)
        assertAmount("412.40", report.categories[2].spent)
        assertAmount("280.00", report.categories[3].spent)
        assertEquals(listOf(35, 28, 22, 15), report.categories.map { it.share })
    }

    @Test
    fun `remaining is monthly limit minus total spent`() {
        val report = compute(budget, allOperations, OCTOBER)

        assertAmount("1862.40", report.totalSpent)
        assertAmount("637.60", report.remaining)
        assertAmount("2500", report.monthlyLimit)
        assertFalse(report.isOverrun)
    }

    @Test
    fun `overrun is reported only for exceeded categories`() {
        val report = compute(budget, allOperations, OCTOBER)
        val leisure = report.categories.single { it.category == "Loisirs" }

        assertTrue(leisure.isOverrun)
        assertAmount("12.40", leisure.overrun)
        assertEquals(1f, leisure.progress)
        report.categories.filter { it.category != "Loisirs" }.forEach {
            assertFalse(it.isOverrun)
            assertAmount("0", it.overrun)
        }
        assertEquals(650f / 700f, report.categories[0].progress, 0.0001f)
    }

    @Test
    fun `other months reuse the current budget limits`() {
        val report = compute(budget, allOperations, YearMonth.of(2026, 9))

        assertEquals(YearMonth.of(2026, 9), report.month)
        assertEquals(budget.categories.map { it.limit }, report.categories.map { it.limit })
        assertAmount("636.59", report.totalSpent)
        assertAmount("1863.41", report.remaining)
        assertAmount("581.60", report.categories[0].spent)
        assertAmount("0", report.categories[1].spent)
        assertEquals(listOf(91, 0, 9, 0), report.categories.map { it.share })
    }

    @Test
    fun `month without expenses gives zero shares`() {
        val report = compute(budget, allOperations, YearMonth.of(2026, 8))

        assertAmount("0", report.totalSpent)
        assertAmount("2500", report.remaining)
        assertTrue(report.categories.all { it.share == 0 && it.progress == 0f })
    }
}
