package com.velia.velia.card.domain.stateflow

import com.velia.velia.card.domain.model.Card
import com.velia.velia.card.domain.model.PaymentOption
import com.velia.velia.card.domain.model.paymentOptionsEditable
import com.velia.velia.card.domain.model.withPaymentOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface CardStateFlow {
    val card: StateFlow<Card?>
    val code: StateFlow<String?>
}

interface MutableCardStateFlow : CardStateFlow {
    fun set(card: Card)
    fun setBlocked(blocked: Boolean)
    fun setPaymentOption(option: PaymentOption, enabled: Boolean): Boolean
    fun revertPaymentOption(option: PaymentOption, enabled: Boolean)
    fun revealCode(code: String)
    fun hideCode()
    fun clear()
    fun asCardStateFlow(): CardStateFlow = ReadOnlyCardStateFlow(this)
}

private class ReadOnlyCardStateFlow(d: CardStateFlow) : CardStateFlow by d

private class CardStateFlowImpl(initial: Card?) : MutableCardStateFlow {
    private val _card = MutableStateFlow(initial)
    override val card = _card.asStateFlow()

    private val _code = MutableStateFlow<String?>(null)
    override val code = _code.asStateFlow()

    override fun set(card: Card) {
        _card.value = card
    }

    override fun setBlocked(blocked: Boolean) {
        _card.update { it?.copy(blocked = blocked) }
        if (blocked) _code.value = null
    }

    override fun setPaymentOption(option: PaymentOption, enabled: Boolean): Boolean {
        val current = _card.value ?: return false
        if (!current.paymentOptionsEditable) return false
        _card.update { it?.withPaymentOption(option, enabled) }
        return true
    }

    override fun revertPaymentOption(option: PaymentOption, enabled: Boolean) {
        _card.update { it?.withPaymentOption(option, enabled) }
    }

    override fun revealCode(code: String) {
        _code.value = code
    }

    override fun hideCode() {
        _code.value = null
    }

    override fun clear() {
        _card.value = null
        _code.value = null
    }
}

fun mutableCardStateFlow(initial: Card? = null): MutableCardStateFlow = CardStateFlowImpl(initial)
