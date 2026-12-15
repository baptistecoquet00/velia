package com.velia.velia.card.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.velia.velia.card.domain.model.Card
import com.velia.velia.card.domain.model.PaymentOption
import com.velia.velia.card.domain.stateflow.CardStateFlow
import com.velia.velia.card.domain.usecase.GetCardUseCase
import com.velia.velia.card.domain.usecase.HideCardCodeUseCase
import com.velia.velia.card.domain.usecase.RevealCardCodeUseCase
import com.velia.velia.card.domain.usecase.ToggleBlockCardUseCase
import com.velia.velia.card.domain.usecase.UpdatePaymentOptionUseCase
import com.velia.velia.core.session.SessionStateFlow
import com.velia.velia.core.ui.LoadState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CardUiState(
    val card: LoadState<Card?> = LoadState.Loading,
    val dialog: CardDialog? = null,
)

sealed interface CardDialog {
    data class ConfirmBlock(val blocked: Boolean) : CardDialog
    data class Code(val code: String?) : CardDialog
}

private enum class DialogKind { CONFIRM_BLOCK, CODE }

private const val COMING_SOON = "Bientôt disponible"
private const val NO_SESSION = "Session expirée. Reconnectez-vous."
private const val GENERIC_ERROR = "Une erreur est survenue"

class CardViewModel(
    private val getCard: GetCardUseCase,
    private val toggleBlockCard: ToggleBlockCardUseCase,
    private val updatePaymentOption: UpdatePaymentOptionUseCase,
    private val revealCardCode: RevealCardCodeUseCase,
    private val hideCardCode: HideCardCodeUseCase,
    cardState: CardStateFlow,
    private val session: SessionStateFlow,
) : ViewModel() {

    private val loadState = MutableStateFlow<LoadState<Unit>>(LoadState.Loading)
    private val dialogKind = MutableStateFlow<DialogKind?>(null)
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    val uiState: StateFlow<CardUiState> = combine(
        loadState,
        cardState.card,
        cardState.code,
        dialogKind,
    ) { load, card, code, kind ->
        CardUiState(
            card = when {
                load is LoadState.Error -> load
                card != null -> LoadState.Success(card)
                load is LoadState.Success -> LoadState.Success(null)
                else -> LoadState.Loading
            },
            dialog = when (kind) {
                DialogKind.CONFIRM_BLOCK -> card?.let { CardDialog.ConfirmBlock(it.blocked) }
                DialogKind.CODE -> CardDialog.Code(code)
                null -> null
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CardUiState())

    init {
        load()
    }

    fun load() {
        val userId = session.session.value?.userId
        if (userId == null) {
            loadState.value = LoadState.Error(NO_SESSION)
            return
        }
        loadState.value = LoadState.Loading
        viewModelScope.launch {
            getCard(userId)
                .onSuccess { loadState.value = LoadState.Success(Unit) }
                .onFailure { loadState.value = LoadState.Error(it.message ?: GENERIC_ERROR) }
        }
    }

    fun onComingSoon() {
        _messages.trySend(COMING_SOON)
    }

    fun onBlockClick() {
        dialogKind.value = DialogKind.CONFIRM_BLOCK
    }

    fun onConfirmBlock() {
        dialogKind.value = null
        viewModelScope.launch {
            toggleBlockCard()
                .onSuccess { _messages.send(if (it.blocked) "Carte bloquée" else "Carte débloquée") }
                .onFailure { _messages.send(it.message ?: GENERIC_ERROR) }
        }
    }

    fun onRevealCode() {
        dialogKind.value = DialogKind.CODE
        viewModelScope.launch {
            revealCardCode().onFailure {
                dialogKind.value = null
                _messages.send(it.message ?: GENERIC_ERROR)
            }
        }
    }

    fun onDismissDialog() {
        if (dialogKind.value == DialogKind.CODE) hideCardCode()
        dialogKind.value = null
    }

    fun onPaymentOptionChange(option: PaymentOption, enabled: Boolean) {
        viewModelScope.launch {
            updatePaymentOption(option, enabled).onFailure { _messages.send(it.message ?: GENERIC_ERROR) }
        }
    }
}
