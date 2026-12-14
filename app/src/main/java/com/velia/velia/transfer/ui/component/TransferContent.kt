package com.velia.velia.transfer.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaError
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.component.VeliaHeaderTitle
import com.velia.velia.core.component.VeliaLoading
import com.velia.velia.core.component.VeliaPrimaryButton
import com.velia.velia.core.component.VeliaTextField
import com.velia.velia.core.format.toEuro
import com.velia.velia.core.theme.OrangeVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.transfer.domain.model.Beneficiary
import com.velia.velia.transfer.ui.SecretCodeDialogState
import com.velia.velia.transfer.ui.TransferScreenState
import com.velia.velia.transfer.ui.TransferUiState
import java.math.BigDecimal

@Composable
fun TransferContent(
    state: TransferUiState,
    onBeneficiarySelected: (Beneficiary) -> Unit,
    onAddBeneficiary: () -> Unit,
    onAmountChange: (String) -> Unit,
    onReasonChange: (String) -> Unit,
    onInstantChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onSecretCodeChange: (String) -> Unit,
    onSecretCodeConfirm: () -> Unit,
    onSecretCodeDismiss: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val form = state.form
    val screen = state.screen
    val amountLabel = (form.amount ?: BigDecimal.ZERO).toEuro()

    Column(modifier = modifier.fillMaxSize().background(Color.White)) {
        VeliaHeader(
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            VeliaHeaderTitle("Nouveau virement")
            if (!screen.loading && screen.loadError == null) {
                RecentBeneficiaries(
                    beneficiaries = form.beneficiaries,
                    selected = form.beneficiary,
                    onSelect = onBeneficiarySelected,
                    onAdd = onAddBeneficiary,
                )
            }
        }
        when {
            screen.loading -> VeliaLoading()
            screen.loadError != null -> VeliaError(screen.loadError, onRetry)
            else -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    FromAccountBlock(form.account)
                    ToBeneficiaryBlock(form.beneficiary)
                    AmountInput(value = form.amountInput, onValueChange = onAmountChange, error = form.error)
                    VeliaTextField(
                        label = "Motif (facultatif)",
                        value = form.reason,
                        onValueChange = onReasonChange,
                        placeholder = "Ex. Restaurant samedi",
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                    )
                    InstantTransferSwitch(checked = form.instant, onCheckedChange = onInstantChange)
                }
                Column(
                    modifier = Modifier.fillMaxWidth().imePadding().padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (screen.sendError != null) {
                        Text(
                            screen.sendError,
                            modifier = Modifier.fillMaxWidth(),
                            color = OrangeVelia,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                    VeliaPrimaryButton(
                        text = "Envoyer $amountLabel",
                        onClick = onSubmit,
                        enabled = form.canSubmit,
                        loading = screen.sending,
                    )
                }
            }
        }
    }

    val dialog = screen.secretCodeDialog
    val beneficiary = form.beneficiary
    if (dialog != null && beneficiary != null) {
        SecretCodeDialog(
            summary = "Saisissez votre code secret pour envoyer $amountLabel à ${beneficiary.firstName} ${beneficiary.lastName}.",
            code = dialog.code,
            error = dialog.error,
            sending = screen.sending,
            onCodeChange = onSecretCodeChange,
            onConfirm = onSecretCodeConfirm,
            onDismiss = onSecretCodeDismiss,
        )
    }
}

@Composable
private fun TransferContentPreview(state: TransferUiState) {
    VeliaTheme {
        TransferContent(
            state = state,
            onBeneficiarySelected = {},
            onAddBeneficiary = {},
            onAmountChange = {},
            onReasonChange = {},
            onInstantChange = {},
            onSubmit = {},
            onSecretCodeChange = {},
            onSecretCodeConfirm = {},
            onSecretCodeDismiss = {},
            onRetry = {},
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun TransferContentFilledPreview() {
    TransferContentPreview(TransferUiState(TransferPreviewData.form, TransferScreenState(loading = false)))
}

@Preview(showSystemUi = true)
@Composable
private fun TransferContentErrorPreview() {
    TransferContentPreview(
        TransferUiState(
            TransferPreviewData.form.copy(amountInput = "20000"),
            TransferScreenState(loading = false, sendError = "Solde insuffisant"),
        ),
    )
}

@Preview(showSystemUi = true)
@Composable
private fun TransferContentDialogPreview() {
    TransferContentPreview(
        TransferUiState(TransferPreviewData.form, TransferScreenState(loading = false, secretCodeDialog = SecretCodeDialogState("123"))),
    )
}

@Preview(showSystemUi = true)
@Composable
private fun TransferContentLoadingPreview() {
    TransferContentPreview(TransferUiState())
}
