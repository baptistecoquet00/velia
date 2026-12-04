package com.velia.velia.card.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.card.domain.model.Card
import com.velia.velia.card.domain.model.PaymentOption
import com.velia.velia.card.domain.model.isEnabled
import com.velia.velia.card.domain.model.paymentOptionsEditable
import com.velia.velia.core.theme.BorderVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.SurfaceVelia
import com.velia.velia.core.theme.VeliaTheme

val PaymentOption.label: String
    get() = when (this) {
        PaymentOption.CONTACTLESS -> "Paiement sans contact"
        PaymentOption.ONLINE -> "Paiements en ligne"
        PaymentOption.FOREIGN -> "Paiements à l'étranger"
    }

@Composable
fun PaymentOptionsList(
    card: Card,
    onPaymentOptionChange: (PaymentOption, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val editable = card.paymentOptionsEditable
    Column(modifier.fillMaxWidth()) {
        PaymentOption.entries.forEachIndexed { index, option ->
            PaymentOptionRow(
                label = option.label,
                checked = card.isEnabled(option),
                enabled = editable,
                onCheckedChange = { onPaymentOptionChange(option, it) },
            )
            if (index < PaymentOption.entries.lastIndex) HorizontalDivider(color = SurfaceVelia)
        }
        if (!editable) {
            Text(
                text = "Débloquez votre carte pour modifier ses options de paiement.",
                modifier = Modifier.padding(top = 8.dp),
                color = MutedVelia,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            )
        }
    }
}

@Composable
private fun PaymentOptionRow(label: String, checked: Boolean, enabled: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = if (enabled) InkVelia else MutedVelia,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
        )
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PurpleVelia,
                checkedBorderColor = PurpleVelia,
                uncheckedThumbColor = MutedVelia,
                uncheckedTrackColor = SurfaceVelia,
                uncheckedBorderColor = BorderVelia,
                disabledCheckedThumbColor = Color.White,
                disabledCheckedTrackColor = PurpleVelia.copy(alpha = 0.38f),
                disabledCheckedBorderColor = Color.Transparent,
                disabledUncheckedThumbColor = BorderVelia,
                disabledUncheckedTrackColor = SurfaceVelia,
                disabledUncheckedBorderColor = BorderVelia,
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentOptionsListPreview() {
    VeliaTheme {
        PaymentOptionsList(previewCard(), { _, _ -> }, Modifier.padding(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentOptionsListBlockedPreview() {
    VeliaTheme {
        PaymentOptionsList(previewCard().copy(blocked = true), { _, _ -> }, Modifier.padding(24.dp))
    }
}
