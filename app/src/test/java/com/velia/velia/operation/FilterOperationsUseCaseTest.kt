package com.velia.velia.operation

import com.velia.velia.operation.domain.model.OperationFilter
import com.velia.velia.operation.domain.model.OperationType
import com.velia.velia.operation.domain.usecase.FilterOperationsUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterOperationsUseCaseTest {
    private val filter = FilterOperationsUseCase()

    private fun names(filter: OperationFilter, query: String = "") =
        this.filter(octoberOperations, filter, query).map { it.name }

    @Test
    fun `all filter with blank query keeps every operation`() {
        assertEquals(octoberOperations, filter(octoberOperations, OperationFilter.ALL, "   "))
    }

    @Test
    fun `type filters keep only matching operations`() {
        assertTrue(filter(octoberOperations, OperationFilter.EXPENSES, "").all { it.type == OperationType.EXPENSE })
        assertEquals(listOf("Salaire Octobre", "CPAM Paris"), names(OperationFilter.INCOME))
        assertEquals(listOf("Lucas Bernard"), names(OperationFilter.TRANSFERS))
        assertEquals(6, names(OperationFilter.EXPENSES).size)
    }

    @Test
    fun `search ignores case`() {
        assertEquals(listOf("EDF"), names(OperationFilter.ALL, "edf"))
        assertEquals(listOf("Monoprix"), names(OperationFilter.ALL, "MONO"))
    }

    @Test
    fun `search ignores accents in both directions`() {
        assertEquals(listOf("EDF"), names(OperationFilter.ALL, "energie"))
        assertEquals(listOf("Cinéma UGC"), names(OperationFilter.ALL, "CINEMA"))
        assertEquals(listOf("Foncia"), names(OperationFilter.ALL, "prélèvement · loyer"))
        assertEquals(listOf("Monoprix"), names(OperationFilter.ALL, "mönoprix"))
    }

    @Test
    fun `search looks into name label and category`() {
        assertEquals(listOf("Cinéma UGC"), names(OperationFilter.ALL, "loisirs"))
        assertEquals(listOf("Salaire Octobre", "CPAM Paris"), names(OperationFilter.ALL, "virement reçu"))
        assertEquals(listOf("Monoprix", "Carrefour Market"), names(OperationFilter.ALL, "courses"))
    }

    @Test
    fun `search and type filter are combined`() {
        assertEquals(listOf("Lucas Bernard"), names(OperationFilter.TRANSFERS, "virement"))
        assertEquals(emptyList<String>(), names(OperationFilter.INCOME, "edf"))
    }
}
