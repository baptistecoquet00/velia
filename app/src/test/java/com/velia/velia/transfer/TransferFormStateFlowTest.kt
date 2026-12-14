package com.velia.velia.transfer

import com.velia.velia.transfer.domain.model.TransferForm
import com.velia.velia.transfer.domain.model.TransferForm.Companion.toAmount
import com.velia.velia.transfer.domain.model.TransferType
import com.velia.velia.transfer.domain.stateflow.mutableTransferFormStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class TransferFormStateFlowTest {

    private fun loadedState(balance: String = "1000.00", overdraftLimit: String? = "500.00") =
        mutableTransferFormStateFlow().apply {
            load(TransferFixtures.account(balance = balance, overdraftLimit = overdraftLimit), listOf(TransferFixtures.lucas, TransferFixtures.sarah))
        }

    @Test
    fun `parses amount with comma`() {
        assertEquals(BigDecimal("150.00"), "150,00".toAmount())
        assertEquals(BigDecimal("150.50"), "150,5".toAmount())
        assertEquals(BigDecimal("150.00"), "150,".toAmount())
        assertEquals(BigDecimal("0.50"), ",5".toAmount())
        assertEquals(BigDecimal("42.00"), "42".toAmount())
    }

    @Test
    fun `rejects invalid amount text`() {
        assertNull("".toAmount())
        assertNull(",".toAmount())
        assertNull("12,345".toAmount())
        assertNull("1,2,3".toAmount())
        assertNull("abc".toAmount())
    }

    @Test
    fun `accepts digits and a single comma with at most two decimals`() {
        val state = loadedState()
        state.updateAmount("150,0")
        state.updateAmount("150,00")
        assertEquals("150,00", state.form.value.amountInput)
        state.updateAmount("150,001")
        assertEquals("150,00", state.form.value.amountInput)
        state.updateAmount("15a")
        assertEquals("150,00", state.form.value.amountInput)
        state.updateAmount("15,0,0")
        assertEquals("150,00", state.form.value.amountInput)
    }

    @Test
    fun `converts dot to comma`() {
        val state = loadedState()
        state.updateAmount("12.5")
        assertEquals("12,5", state.form.value.amountInput)
        assertEquals(BigDecimal("12.50"), state.form.value.amount)
    }

    @Test
    fun `valid amount within balance can be submitted`() {
        val state = loadedState()
        state.updateAmount("150,00")
        val form = state.form.value
        assertNull(form.error)
        assertTrue(form.canSubmit)
    }

    @Test
    fun `empty amount cannot be submitted but shows no error`() {
        val form = loadedState().form.value
        assertNull(form.amount)
        assertNull(form.error)
        assertFalse(form.canSubmit)
    }

    @Test
    fun `zero amount is rejected`() {
        val state = loadedState()
        state.updateAmount("0,00")
        assertEquals(TransferForm.ERROR_ZERO_AMOUNT, state.form.value.error)
        assertFalse(state.form.value.canSubmit)
    }

    @Test
    fun `amount up to balance plus overdraft is accepted`() {
        val state = loadedState(balance = "1000.00", overdraftLimit = "500.00")
        state.updateAmount("1500,00")
        assertTrue(state.form.value.canSubmit)
    }

    @Test
    fun `amount above balance plus overdraft is rejected`() {
        val state = loadedState(balance = "1000.00", overdraftLimit = "500.00")
        state.updateAmount("1500,01")
        assertEquals(TransferForm.ERROR_INSUFFICIENT_FUNDS, state.form.value.error)
        assertFalse(state.form.value.canSubmit)
    }

    @Test
    fun `missing overdraft limit counts as zero`() {
        val state = loadedState(balance = "100.00", overdraftLimit = null)
        state.updateAmount("100,01")
        assertEquals(TransferForm.ERROR_INSUFFICIENT_FUNDS, state.form.value.error)
        state.updateAmount("100")
        assertTrue(state.form.value.canSubmit)
    }

    @Test
    fun `beneficiary is required`() {
        val state = mutableTransferFormStateFlow()
        state.load(TransferFixtures.account(), emptyList())
        state.updateAmount("10")
        assertEquals(TransferForm.ERROR_MISSING_BENEFICIARY, state.form.value.error)
        assertFalse(state.form.value.canSubmit)
    }

    @Test
    fun `first beneficiary is selected on load and selection can change`() {
        val state = loadedState()
        assertEquals(TransferFixtures.lucas, state.form.value.beneficiary)
        state.selectBeneficiary(TransferFixtures.sarah)
        assertEquals(TransferFixtures.sarah, state.form.value.beneficiary)
    }

    @Test
    fun `type follows instant option`() {
        val state = loadedState()
        assertEquals(TransferType.INSTANT, state.form.value.type)
        state.setInstant(false)
        assertEquals(TransferType.STANDARD, state.form.value.type)
        state.setInstant(true)
        assertEquals(TransferType.INSTANT, state.form.value.type)
    }

    @Test
    fun `reason is limited to 140 characters`() {
        val state = loadedState()
        state.updateReason("a".repeat(200))
        assertEquals(TransferForm.REASON_MAX_LENGTH, state.form.value.reason.length)
    }

    @Test
    fun `reset clears input and keeps account`() {
        val state = loadedState()
        state.selectBeneficiary(TransferFixtures.sarah)
        state.updateAmount("150")
        state.updateReason("Cinéma")
        state.setInstant(false)
        state.reset()
        val form = state.form.value
        assertEquals("", form.amountInput)
        assertEquals("", form.reason)
        assertTrue(form.instant)
        assertEquals(TransferFixtures.lucas, form.beneficiary)
        assertEquals(1, form.account?.id)
    }
}
