package com.velia.velia.card.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.velia.velia.card.domain.model.Card
import com.velia.velia.card.domain.model.PaymentOption
import com.velia.velia.card.domain.model.usageRatio
import com.velia.velia.card.ui.CardDialog
import com.velia.velia.card.ui.CardUiState
import com.velia.velia.core.component.VeliaError
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.component.VeliaHeaderIconButton
import com.velia.velia.core.component.VeliaHeaderTitle
import com.velia.velia.core.component.VeliaLoading
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.core.ui.LoadState
import java.math.BigDecimal
import java.time.LocalDate

private val CardOverlap = 116.dp

@Composable
fun CardsContent(
    state: CardUiState,
    snackbarHostState: SnackbarHostState,
    onAddCard: () -> Unit,
    onBlockClick: () -> Unit,
    onConfirmBlock: () -> Unit,
    onSettingsClick: () -> Unit,
    onRevealCode: () -> Unit,
    onDismissDialog: () -> Unit,
    onPaymentOptionChange: (PaymentOption, Boolean) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().background(Color.White)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            VeliaHeader(contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 140.dp)) {
                VeliaHeaderTitle(
                    title = "Mes cartes",
                    actions = { VeliaHeaderIconButton(Icons.Rounded.Add, "Ajouter une carte", onAddCard) },
                )
            }
            when (val card = state.card) {
                LoadState.Loading -> VeliaLoading()
                is LoadState.Error -> VeliaError(card.message, onRetry)
                is LoadState.Success -> card.data?.let {
                    CardDetails(
                        card = it,
                        onBlockClick = onBlockClick,
                        onSettingsClick = onSettingsClick,
                        onRevealCode = onRevealCode,
                        onPaymentOptionChange = onPaymentOptionChange,
                    )
                } ?: CardsEmptyState(onOrderCard = onAddCard, modifier = Modifier.overlapAbove(CardOverlap))
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }

    when (val dialog = state.dialog) {
        is CardDialog.ConfirmBlock -> ConfirmBlockDialog(dialog.blocked, onConfirmBlock, onDismissDialog)
        is CardDialog.Code -> CardCodeDialog(dialog.code, onDismissDialog)
        null -> Unit
    }
}

@Composable
private fun CardDetails(
    card: Card,
    onBlockClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRevealCode: () -> Unit,
    onPaymentOptionChange: (PaymentOption, Boolean) -> Unit,
) {
    CardVisual(card, Modifier.overlapAbove(CardOverlap).padding(horizontal = 24.dp))
    Column(
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 34.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CardActions(card.blocked, onBlockClick, onSettingsClick, onRevealCode)
        SpendingLimitCard(card.spentAmount, card.spendingLimit, card.usageRatio)
        PaymentOptionsList(card, onPaymentOptionChange)
    }
}

private fun Modifier.overlapAbove(overlap: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val shift = overlap.roundToPx()
    layout(placeable.width, (placeable.height - shift).coerceAtLeast(0)) {
        placeable.place(0, -shift)
    }
}

internal fun previewCard() = Card(
    id = 1,
    accountId = 1,
    lastName = "Martin",
    firstName = "Camille",
    number = "4970123456784821",
    tier = "Premium",
    expirationDate = LocalDate.of(2029, 9, 30),
    spendingLimit = BigDecimal("3000"),
    spentAmount = BigDecimal("1140"),
    blocked = false,
    contactlessEnabled = true,
    onlinePaymentEnabled = true,
    foreignPaymentEnabled = false,
)

@Composable
private fun CardsContentPreviewFor(state: CardUiState) {
    VeliaTheme {
        CardsContent(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            onAddCard = {},
            onBlockClick = {},
            onConfirmBlock = {},
            onSettingsClick = {},
            onRevealCode = {},
            onDismissDialog = {},
            onPaymentOptionChange = { _, _ -> },
            onRetry = {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun CardsContentPreview() {
    CardsContentPreviewFor(CardUiState(card = LoadState.Success(previewCard())))
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun CardsContentBlockedPreview() {
    CardsContentPreviewFor(CardUiState(card = LoadState.Success(previewCard().copy(blocked = true))))
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun CardsContentLoadingPreview() {
    CardsContentPreviewFor(CardUiState())
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun CardsContentErrorPreview() {
    CardsContentPreviewFor(CardUiState(card = LoadState.Error("Serveur injoignable. Vérifiez votre connexion.")))
}
