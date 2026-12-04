package com.velia.velia.card.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velia.velia.card.data.CardApi
import com.velia.velia.card.data.RemoteCardRepository
import com.velia.velia.card.domain.stateflow.mutableCardStateFlow
import com.velia.velia.card.domain.usecase.GetCardUseCase
import com.velia.velia.card.domain.usecase.HideCardCodeUseCase
import com.velia.velia.card.domain.usecase.RevealCardCodeUseCase
import com.velia.velia.card.domain.usecase.ToggleBlockCardUseCase
import com.velia.velia.card.domain.usecase.UpdatePaymentOptionUseCase
import com.velia.velia.card.ui.component.CardsContent
import com.velia.velia.core.di.veliaViewModel

@Composable
fun CardsRoute() {
    val viewModel = veliaViewModel { c ->
        val state = mutableCardStateFlow()
        val repository = RemoteCardRepository(c.retrofit.create(CardApi::class.java))
        CardViewModel(
            getCard = GetCardUseCase(repository, state),
            toggleBlockCard = ToggleBlockCardUseCase(repository, state),
            updatePaymentOption = UpdatePaymentOptionUseCase(repository, state),
            revealCardCode = RevealCardCodeUseCase(repository, state),
            hideCardCode = HideCardCodeUseCase(state),
            cardState = state.asCardStateFlow(),
            session = c.session.asSessionStateFlow(),
        )
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    CardsContent(
        state = uiState,
        snackbarHostState = snackbarHostState,
        onAddCard = viewModel::onComingSoon,
        onBlockClick = viewModel::onBlockClick,
        onConfirmBlock = viewModel::onConfirmBlock,
        onSettingsClick = viewModel::onComingSoon,
        onRevealCode = viewModel::onRevealCode,
        onDismissDialog = viewModel::onDismissDialog,
        onPaymentOptionChange = viewModel::onPaymentOptionChange,
        onRetry = viewModel::load,
    )
}
