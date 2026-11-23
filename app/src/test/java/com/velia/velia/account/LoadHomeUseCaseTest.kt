package com.velia.velia.account

import com.velia.velia.account.domain.model.AccountType
import com.velia.velia.account.domain.stateflow.mutableHomeStateFlow
import com.velia.velia.account.domain.usecase.GetAccountsUseCase
import com.velia.velia.account.domain.usecase.GetMainAccountUseCase
import com.velia.velia.account.domain.usecase.GetRecentOperationsUseCase
import com.velia.velia.account.domain.usecase.LoadHomeUseCase
import com.velia.velia.core.session.Session
import com.velia.velia.core.session.mutableSessionStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class LoadHomeUseCaseTest {
    private val base = LocalDateTime.of(2026, 10, 29, 12, 0)
    private val session = mutableSessionStateFlow().apply { open(Session(userId = 1, firstName = "Camille", lastName = "Martin")) }
    private val home = mutableHomeStateFlow()
    private val accounts = FakeAccountRepository(
        Result.success(
            listOf(
                account(10, AccountType.SAVINGS, "Livret A"),
                account(11, AccountType.CHECKING, "Compte courant"),
                account(12, AccountType.CHECKING, "Compte joint"),
            ),
        ),
    )
    private val operations = FakeOperationRepository(
        Result.success((1..5).map { operation(it, base.minusDays(it.toLong())) }),
    )

    private fun loadHome() = LoadHomeUseCase(
        session = session.asSessionStateFlow(),
        home = home,
        getAccounts = GetAccountsUseCase(accounts),
        getMainAccount = GetMainAccountUseCase(),
        getRecentOperations = GetRecentOperationsUseCase(operations),
    )

    @Test
    fun `loads accounts, main account and the three latest operations`() = runTest {
        loadHome()()

        val state = home.home.value
        assertEquals(listOf(1), accounts.requestedUserIds)
        assertEquals(listOf(11), operations.requestedAccountIds)
        assertEquals("Camille", state.session?.firstName)
        assertEquals(3, state.accounts.size)
        assertEquals(11, state.mainAccount?.id)
        assertEquals(listOf(10, 12), state.otherAccounts.map { it.id })
        assertEquals(listOf(1, 2, 3), state.recentOperations.map { it.id })
        assertFalse(state.loading)
        assertNull(state.error)
    }

    @Test
    fun `propagates the accounts error and skips operations`() = runTest {
        accounts.result = Result.failure(IllegalStateException("Serveur injoignable. Vérifiez votre connexion."))

        loadHome()()

        val state = home.home.value
        assertEquals("Serveur injoignable. Vérifiez votre connexion.", state.error)
        assertFalse(state.loading)
        assertTrue(operations.requestedAccountIds.isEmpty())
    }

    @Test
    fun `propagates the operations error`() = runTest {
        operations.result = Result.failure(IllegalStateException("Erreur serveur (500)"))

        loadHome()()

        val state = home.home.value
        assertEquals("Erreur serveur (500)", state.error)
        assertFalse(state.loading)
        assertTrue(state.recentOperations.isEmpty())
    }

    @Test
    fun `clears a previous error after a successful retry`() = runTest {
        accounts.result = Result.failure(IllegalStateException("Erreur"))
        loadHome()()
        accounts.result = Result.success(listOf(account(11, AccountType.CHECKING)))

        loadHome()()

        assertNull(home.home.value.error)
        assertEquals(11, home.home.value.mainAccount?.id)
    }

    @Test
    fun `fails without calling the server when no user is logged in`() = runTest {
        session.close()

        loadHome()()

        assertEquals(LoadHomeUseCase.NO_SESSION, home.home.value.error)
        assertTrue(accounts.requestedUserIds.isEmpty())
    }

    @Test
    fun `has no main account nor operations when there is no checking account`() = runTest {
        accounts.result = Result.success(listOf(account(10, AccountType.SAVINGS)))

        loadHome()()

        val state = home.home.value
        assertNull(state.mainAccount)
        assertTrue(state.recentOperations.isEmpty())
        assertTrue(operations.requestedAccountIds.isEmpty())
        assertNull(state.error)
    }
}
