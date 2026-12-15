package com.velia.velia.card

import com.velia.velia.card.data.CardPatchBody
import com.velia.velia.card.domain.model.CardBlockedException
import com.velia.velia.card.domain.model.PaymentOption
import com.velia.velia.card.domain.model.usageRatio
import com.velia.velia.card.domain.stateflow.mutableCardStateFlow
import com.velia.velia.card.domain.usecase.GetCardUseCase
import com.velia.velia.card.domain.usecase.HideCardCodeUseCase
import com.velia.velia.card.domain.usecase.RevealCardCodeUseCase
import com.velia.velia.card.domain.usecase.ToggleBlockCardUseCase
import com.velia.velia.card.domain.usecase.UpdatePaymentOptionUseCase
import com.velia.velia.core.network.ApiException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CardUseCasesTest {

    private val repository = FakeCardRepository()
    private val state = mutableCardStateFlow()

    @Test
    fun `get card stores the first card`() = runTest {
        val result = GetCardUseCase(repository, state)(userId = 1)

        assertTrue(result.isSuccess)
        assertEquals(sampleCard(), state.card.value)
    }

    @Test
    fun `get card succeeds with no card when the user has none`() = runTest {
        state.set(sampleCard())
        repository.cards = emptyList()

        val result = GetCardUseCase(repository, state)(userId = 1)

        assertTrue(result.isSuccess)
        assertNull(result.getOrNull())
        assertNull(state.card.value)
    }

    @Test
    fun `toggle block applies optimistically then keeps the server card`() = runTest {
        state.set(sampleCard())
        repository.gate = CompletableDeferred()

        val pending = async { ToggleBlockCardUseCase(repository, state)() }
        runCurrent()

        assertTrue(state.card.value!!.blocked)

        repository.gate!!.complete(Unit)
        val result = pending.await()

        assertTrue(result.isSuccess)
        assertTrue(state.card.value!!.blocked)
        assertEquals(listOf(CardPatchBody(blocked = true)), repository.patches)
    }

    @Test
    fun `toggle block rolls back when the request fails`() = runTest {
        state.set(sampleCard())
        repository.gate = CompletableDeferred()
        repository.failure = ApiException(500, "Erreur serveur (500)")

        val pending = async { ToggleBlockCardUseCase(repository, state)() }
        runCurrent()
        assertTrue(state.card.value!!.blocked)

        repository.gate!!.complete(Unit)
        val result = pending.await()

        assertTrue(result.isFailure)
        assertFalse(state.card.value!!.blocked)
    }

    @Test
    fun `unblocking rolls back to blocked when the request fails`() = runTest {
        repository.cards = listOf(sampleCard(blocked = true))
        state.set(sampleCard(blocked = true))
        repository.failure = ApiException(null, "Serveur injoignable. Vérifiez votre connexion.")

        val result = ToggleBlockCardUseCase(repository, state)()

        assertTrue(result.isFailure)
        assertTrue(state.card.value!!.blocked)
    }

    @Test
    fun `payment option update is optimistic`() = runTest {
        state.set(sampleCard())
        repository.gate = CompletableDeferred()

        val pending = async { UpdatePaymentOptionUseCase(repository, state)(PaymentOption.FOREIGN, true) }
        runCurrent()
        assertTrue(state.card.value!!.foreignPaymentEnabled)

        repository.gate!!.complete(Unit)
        assertTrue(pending.await().isSuccess)
        assertTrue(state.card.value!!.foreignPaymentEnabled)
        assertEquals(listOf(CardPatchBody(foreignPaymentEnabled = true)), repository.patches)
    }

    @Test
    fun `payment option rolls back when the request fails`() = runTest {
        state.set(sampleCard())
        repository.failure = ApiException(500, "Erreur serveur (500)")

        val result = UpdatePaymentOptionUseCase(repository, state)(PaymentOption.CONTACTLESS, false)

        assertTrue(result.isFailure)
        assertTrue(state.card.value!!.contactlessEnabled)
    }

    @Test
    fun `payment options are locked when the card is blocked`() = runTest {
        state.set(sampleCard(blocked = true))

        val result = UpdatePaymentOptionUseCase(repository, state)(PaymentOption.ONLINE, false)

        assertTrue(result.exceptionOrNull() is CardBlockedException)
        assertTrue(state.card.value!!.onlinePaymentEnabled)
        assertTrue(repository.patches.isEmpty())
    }

    @Test
    fun `state flow refuses payment option changes on a blocked card`() {
        state.set(sampleCard(blocked = true))

        assertFalse(state.setPaymentOption(PaymentOption.FOREIGN, true))
        assertFalse(state.card.value!!.foreignPaymentEnabled)
    }

    @Test
    fun `reveal code stores the code and hide clears it`() = runTest {
        state.set(sampleCard())

        val result = RevealCardCodeUseCase(repository, state)()

        assertEquals("4821", result.getOrNull())
        assertEquals("4821", state.code.value)

        HideCardCodeUseCase(state)()
        assertNull(state.code.value)
    }

    @Test
    fun `blocking the card hides a revealed code`() {
        state.set(sampleCard())
        state.revealCode("4821")

        state.setBlocked(true)

        assertNull(state.code.value)
    }

    @Test
    fun `usage ratio is the spent share of the limit`() {
        assertEquals(0.38f, sampleCard().usageRatio, 0.001f)
    }
}
