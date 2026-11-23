package com.velia.velia.account

import com.velia.velia.account.domain.usecase.GetRecentOperationsUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class GetRecentOperationsUseCaseTest {
    private val base = LocalDateTime.of(2026, 10, 29, 12, 0)

    @Test
    fun `keeps the three most recent operations sorted by date descending`() = runTest {
        val repository = FakeOperationRepository(
            Result.success(
                listOf(
                    operation(1, base.minusDays(5)),
                    operation(2, base),
                    operation(3, base.minusDays(1)),
                    operation(4, base.minusHours(2)),
                    operation(5, base.minusDays(3)),
                ),
            ),
        )

        val result = GetRecentOperationsUseCase(repository)(accountId = 7)

        assertEquals(listOf(2, 4, 3), result.getOrThrow().map { it.id })
        assertEquals(listOf(7), repository.requestedAccountIds)
    }

    @Test
    fun `returns every operation when there are fewer than three`() = runTest {
        val repository = FakeOperationRepository(Result.success(listOf(operation(1, base.minusDays(1)), operation(2, base))))

        val result = GetRecentOperationsUseCase(repository)(accountId = 1)

        assertEquals(listOf(2, 1), result.getOrThrow().map { it.id })
    }

    @Test
    fun `propagates the repository failure`() = runTest {
        val repository = FakeOperationRepository(Result.failure(IllegalStateException("Serveur injoignable")))

        val result = GetRecentOperationsUseCase(repository)(accountId = 1)

        assertTrue(result.isFailure)
        assertEquals("Serveur injoignable", result.exceptionOrNull()?.message)
    }
}
