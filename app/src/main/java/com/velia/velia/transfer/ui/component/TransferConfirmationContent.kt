package com.velia.velia.transfer.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaError
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.component.VeliaHeaderIconButton
import com.velia.velia.core.component.VeliaLoading
import com.velia.velia.core.component.VeliaPrimaryButton
import com.velia.velia.core.component.VeliaSecondaryButton
import com.velia.velia.core.format.maskedIban
import com.velia.velia.core.format.toDateTime
import com.velia.velia.core.format.toEuro
import com.velia.velia.core.theme.BorderVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.core.ui.LoadState
import com.velia.velia.transfer.domain.model.Transfer
import com.velia.velia.transfer.domain.model.TransferType

@Composable
fun TransferConfirmationContent(
    state: LoadState<Transfer>,
    onDownloadReceipt: () -> Unit,
    onBackHome: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(Color.White)) {
        when (state) {
            LoadState.Loading -> {
                ConfirmationHeader(transfer = null, onClose = onBackHome)
                VeliaLoading()
            }
            is LoadState.Error -> {
                ConfirmationHeader(transfer = null, onClose = onBackHome)
                VeliaError(state.message, onRetry)
            }
            is LoadState.Success -> {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    ConfirmationHeader(transfer = state.data, onClose = onBackHome)
                    TransferSummaryCard(
                        transfer = state.data,
                        modifier = Modifier.padding(horizontal = 24.dp).offset(y = (-40).dp),
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 24.dp, end = 24.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    VeliaSecondaryButton(
                        text = "Télécharger le justificatif",
                        onClick = onDownloadReceipt,
                        leadingIcon = {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = PurpleVelia, modifier = Modifier.size(20.dp))
                        },
                    )
                    VeliaPrimaryButton(text = "Retour à l'accueil", onClick = onBackHome)
                }
            }
        }
    }
}

@Composable
private fun ConfirmationHeader(transfer: Transfer?, onClose: () -> Unit) {
    VeliaHeader(
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 24.dp, bottom = if (transfer != null) 72.dp else 28.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            VeliaHeaderIconButton(Icons.Rounded.Close, "Fermer", onClose)
        }
        if (transfer != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                SuccessBadge()
                Text(
                    "Virement envoyé !",
                    modifier = Modifier.padding(top = 8.dp),
                    textAlign = TextAlign.Center,
                    style = TextStyle(fontFamily = Manrope, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White),
                )
                Text(
                    "${transfer.beneficiaryName} recevra l'argent ${transfer.type.deliveryDelay()}.",
                    textAlign = TextAlign.Center,
                    style = TextStyle(fontFamily = Manrope, fontSize = 15.sp, lineHeight = 22.sp, color = OnHeaderSoftColor),
                )
            }
        }
    }
}

@Composable
private fun SuccessBadge() {
    Box(
        modifier = Modifier.size(116.dp).background(Color.White.copy(alpha = 0.2f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(96.dp).background(Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Check, contentDescription = "Succès", tint = PurpleVelia, modifier = Modifier.size(44.dp))
        }
    }
}

@Composable
private fun TransferSummaryCard(transfer: Transfer, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, shape, ambientColor = CardShadowColor, spotColor = CardShadowColor)
            .background(Color.White, shape)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val stroke = 1.dp.toPx()
                    drawLine(
                        color = BorderVelia,
                        start = Offset(0f, size.height - stroke / 2),
                        end = Offset(size.width, size.height - stroke / 2),
                        strokeWidth = stroke,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
                    )
                }
                .padding(bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("Montant envoyé", color = MutedVelia, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
            Text(
                transfer.amount.toEuro(),
                style = TextStyle(fontFamily = Manrope, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp, color = InkVelia),
            )
        }
        DetailRow("Bénéficiaire", transfer.beneficiaryName)
        DetailRow("IBAN", transfer.iban.maskedIban())
        DetailRow("Motif", transfer.reason.ifBlank { "—" })
        DetailRow("Date", transfer.date.toDateTime())
        DetailRow("Type", transfer.type.label())
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(label, color = MutedVelia, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            modifier = Modifier.weight(1f),
            color = InkVelia,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
        )
    }
}

private fun TransferType.label(): String = when (this) {
    TransferType.INSTANT -> "Instantané"
    TransferType.STANDARD -> "Classique"
    TransferType.SCHEDULED -> "Différé"
}

private fun TransferType.deliveryDelay(): String = when (this) {
    TransferType.INSTANT -> "dans quelques secondes"
    TransferType.STANDARD -> "sous 24 h ouvrées"
    TransferType.SCHEDULED -> "à la date prévue"
}

@Preview(showSystemUi = true)
@Composable
private fun TransferConfirmationContentPreview() {
    VeliaTheme {
        TransferConfirmationContent(LoadState.Success(TransferPreviewData.transfer), {}, {}, {})
    }
}

@Preview(showSystemUi = true)
@Composable
private fun TransferConfirmationStandardPreview() {
    VeliaTheme {
        TransferConfirmationContent(
            LoadState.Success(TransferPreviewData.transfer.copy(type = TransferType.STANDARD, reason = "")),
            {},
            {},
            {},
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun TransferConfirmationLoadingPreview() {
    VeliaTheme {
        TransferConfirmationContent(LoadState.Loading, {}, {}, {})
    }
}
