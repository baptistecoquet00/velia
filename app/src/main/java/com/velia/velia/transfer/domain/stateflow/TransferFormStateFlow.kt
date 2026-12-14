package com.velia.velia.transfer.domain.stateflow

import com.velia.velia.account.domain.model.Account
import com.velia.velia.transfer.domain.model.Beneficiary
import com.velia.velia.transfer.domain.model.TransferForm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface TransferFormStateFlow {
    val form: StateFlow<TransferForm>
}

interface MutableTransferFormStateFlow : TransferFormStateFlow {
    fun load(account: Account, beneficiaries: List<Beneficiary>)
    fun selectBeneficiary(beneficiary: Beneficiary)
    fun updateAmount(text: String)
    fun updateReason(text: String)
    fun setInstant(instant: Boolean)
    fun reset()
    fun asTransferFormStateFlow(): TransferFormStateFlow = ReadOnlyTransferFormStateFlow(this)
}

private class ReadOnlyTransferFormStateFlow(d: TransferFormStateFlow) : TransferFormStateFlow by d

private class TransferFormStateFlowImpl(initial: TransferForm) : MutableTransferFormStateFlow {
    private val _form = MutableStateFlow(initial)
    override val form = _form.asStateFlow()

    override fun load(account: Account, beneficiaries: List<Beneficiary>) = _form.update { current ->
        current.copy(
            account = account,
            beneficiaries = beneficiaries,
            beneficiary = beneficiaries.firstOrNull { it.userId == current.beneficiary?.userId } ?: beneficiaries.firstOrNull(),
        )
    }

    override fun selectBeneficiary(beneficiary: Beneficiary) = _form.update { it.copy(beneficiary = beneficiary) }

    override fun updateAmount(text: String) {
        val normalized = text.replace('.', ',').filter { !it.isWhitespace() }
        if (TransferForm.isValidAmountInput(normalized)) _form.update { it.copy(amountInput = normalized) }
    }

    override fun updateReason(text: String) = _form.update { it.copy(reason = text.take(TransferForm.REASON_MAX_LENGTH)) }

    override fun setInstant(instant: Boolean) = _form.update { it.copy(instant = instant) }

    override fun reset() = _form.update {
        TransferForm(account = it.account, beneficiaries = it.beneficiaries, beneficiary = it.beneficiaries.firstOrNull())
    }
}

fun mutableTransferFormStateFlow(initial: TransferForm = TransferForm()): MutableTransferFormStateFlow =
    TransferFormStateFlowImpl(initial)
