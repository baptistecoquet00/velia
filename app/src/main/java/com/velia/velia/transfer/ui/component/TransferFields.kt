package com.velia.velia.transfer.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.account.domain.model.Account
import com.velia.velia.core.component.VeliaAvatar
import com.velia.velia.core.format.maskedIban
import com.velia.velia.core.format.toEuro
import com.velia.velia.core.theme.DividerVelia
import com.velia.velia.core.theme.InkSecondaryVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.OrangeVelia
import com.velia.velia.core.theme.PurpleSoftVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.transfer.domain.model.Beneficiary

private val FieldLabelStyle = TextStyle(fontFamily = Manrope, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkSecondaryVelia)
private val BlockShape = RoundedCornerShape(16.dp)

@Composable
private fun LabeledBlock(label: String, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = FieldLabelStyle)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, DividerVelia, BlockShape)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}

@Composable
private fun BlockTexts(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            title,
            color = InkVelia,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
        )
        Text(subtitle, color = MutedVelia, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
    }
}

@Composable
fun FromAccountBlock(account: Account?, modifier: Modifier = Modifier) {
    LabeledBlock("Depuis", modifier) {
        Box(
            modifier = Modifier.size(40.dp).background(PurpleSoftVelia, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = PurpleVelia, modifier = Modifier.size(20.dp))
        }
        BlockTexts(
            title = account?.label ?: "Compte courant",
            subtitle = "Disponible : ${account?.balance?.toEuro() ?: "—"}",
            modifier = Modifier.weight(1f),
        )
        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MutedVelia, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun ToBeneficiaryBlock(beneficiary: Beneficiary?, modifier: Modifier = Modifier) {
    LabeledBlock("Vers", modifier) {
        if (beneficiary != null) {
            VeliaAvatar(firstName = beneficiary.firstName, lastName = beneficiary.lastName, size = 40.dp)
            BlockTexts(
                title = "${beneficiary.firstName} ${beneficiary.lastName}",
                subtitle = beneficiary.iban.maskedIban(),
                modifier = Modifier.weight(1f),
            )
        } else {
            BlockTexts(
                title = "Aucun bénéficiaire",
                subtitle = "Choisissez un bénéficiaire ci-dessus",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun AmountInput(
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("Montant", style = FieldLabelStyle)
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val amountStyle = TextStyle(
                fontFamily = Manrope,
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1.5).sp,
                color = InkVelia,
                textAlign = TextAlign.End,
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = amountStyle,
                cursorBrush = SolidColor(PurpleVelia),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                modifier = Modifier.width(170.dp).heightIn(min = 56.dp).semantics { contentDescription = "Montant en euros" },
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterEnd) {
                        if (value.isEmpty()) Text("0,00", style = amountStyle.copy(color = DividerVelia))
                        inner()
                    }
                },
            )
            Text(
                "€",
                color = PurpleVelia,
                modifier = Modifier.padding(bottom = 6.dp),
                style = TextStyle(fontFamily = Manrope, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold),
            )
        }
        if (error != null) {
            Text(error, color = OrangeVelia, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp))
        }
    }
}

@Composable
fun InstantTransferSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Virement instantané",
            modifier = Modifier.weight(1f),
            color = InkVelia,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
        )
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = PurpleVelia,
                checkedThumbColor = Color.White,
                uncheckedBorderColor = DividerVelia,
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TransferFieldsPreview() {
    VeliaTheme {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            FromAccountBlock(TransferPreviewData.account)
            ToBeneficiaryBlock(TransferPreviewData.beneficiaries.first())
            AmountInput("150,00", {}, null)
            AmountInput("", {}, "Montant supérieur au solde disponible, découvert compris")
            InstantTransferSwitch(true, {})
        }
    }
}
