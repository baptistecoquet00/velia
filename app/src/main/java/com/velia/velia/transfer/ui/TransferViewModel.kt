package com.velia.velia.transfer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.velia.velia.core.session.SessionStateFlow
import com.velia.velia.transfer.domain.model.Beneficiary
import com.velia.velia.transfer.domain.model.SecretCode
import com.velia.velia.transfer.domain.model.TransferException
import com.velia.velia.transfer.domain.model.TransferForm
import com.velia.velia.transfer.domain.stateflow.MutableTransferFormStateFlow
import com.velia.velia.transfer.domain.stateflow.TransferFormStateFlow
import com.velia.velia.transfer.domain.stateflow.mutableTransferFormStateFlow
import com.velia.velia.transfer.domain.usecase.LoadTransferFormUseCase
import com.velia.velia.transfer.domain.usecase.SendTransferUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SecretCodeDialogState(val code: String = "", val error: String? = null)

data class TransferScreenState(
    val loading: Boolean = true,
    val loadError: String? = null,
    val secretCodeDialog: SecretCodeDialogState? = null,
    val sending: Boolean = false,
    val sendError: String? = null,
)

data class TransferUiState(
    val form: TransferForm = TransferForm(),
    val screen: TransferScreenState = TransferScreenState(),
)

class TransferViewModel(
    private val loadTransferForm: LoadTransferFormUseCase,
    private val sendTransfer: SendTransferUseCase,
    private val session: SessionStateFlow,
    private val formState: MutableTransferFormStateFlow = mutableTransferFormStateFlow(),
) : ViewModel() {

    val form: TransferFormStateFlow = formState.asTransferFormStateFlow()

    private val screen = MutableStateFlow(TransferScreenState())

    val uiState: StateFlow<TransferUiState> = combine(formState.form, screen) { form, screen -> TransferUiState(form, screen) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, TransferUiState(formState.form.value, screen.value))

    private val sentChannel = Channel<Int>(Channel.BUFFERED)
    val sent: Flow<Int> = sentChannel.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        val userId = session.session.value?.userId
        if (userId == null) {
            screen.update { it.copy(loading = false, loadError = "Session expirée. Reconnectez-vous.") }
            return
        }
        screen.update { it.copy(loading = true, loadError = null) }
        viewModelScope.launch {
            loadTransferForm(userId).fold(
                onSuccess = { source ->
                    formState.load(source.account, source.beneficiaries)
                    screen.update { it.copy(loading = false) }
                },
                onFailure = { error ->
                    screen.update { it.copy(loading = false, loadError = error.message ?: "Une erreur est survenue") }
                },
            )
        }
    }

    fun onBeneficiarySelected(beneficiary: Beneficiary) {
        formState.selectBeneficiary(beneficiary)
        clearSendError()
    }

    fun onAmountChange(text: String) {
        formState.updateAmount(text)
        clearSendError()
    }

    fun onReasonChange(text: String) {
        formState.updateReason(text)
        clearSendError()
    }

    fun onInstantChange(instant: Boolean) {
        formState.setInstant(instant)
        clearSendError()
    }

    fun onSubmit() {
        if (!formState.form.value.canSubmit) return
        screen.update { it.copy(secretCodeDialog = SecretCodeDialogState(), sendError = null) }
    }

    fun onSecretCodeChange(input: String) {
        screen.update { state ->
            state.copy(secretCodeDialog = state.secretCodeDialog?.copy(code = SecretCode.sanitize(input), error = null))
        }
    }

    fun onSecretCodeDismiss() {
        if (screen.value.sending) return
        screen.update { it.copy(secretCodeDialog = null) }
    }

    fun onSecretCodeConfirm() {
        val dialog = screen.value.secretCodeDialog ?: return
        if (screen.value.sending) return
        screen.update { it.copy(sending = true) }
        viewModelScope.launch {
            sendTransfer(formState.form.value, dialog.code).fold(
                onSuccess = { transfer ->
                    formState.reset()
                    screen.update { it.copy(sending = false, secretCodeDialog = null, sendError = null) }
                    sentChannel.send(transfer.id)
                    refreshAccount()
                },
                onFailure = { error ->
                    if (error is TransferException.InvalidSecretCode) {
                        screen.update { it.copy(sending = false, secretCodeDialog = dialog.copy(error = error.message)) }
                    } else {
                        screen.update {
                            it.copy(sending = false, secretCodeDialog = null, sendError = error.message ?: "Le virement a échoué")
                        }
                    }
                },
            )
        }
    }

    private suspend fun refreshAccount() {
        val userId = session.session.value?.userId ?: return
        loadTransferForm(userId).onSuccess { formState.load(it.account, it.beneficiaries) }
    }

    private fun clearSendError() {
        if (screen.value.sendError != null) screen.update { it.copy(sendError = null) }
    }
}
