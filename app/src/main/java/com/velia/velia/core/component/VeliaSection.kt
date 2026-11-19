package com.velia.velia.core.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.format.toSignedEuro
import com.velia.velia.core.theme.GreenVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.PurpleVelia
import java.math.BigDecimal

/** Titre de section avec lien optionnel à droite ("Mes comptes" … "Tout voir"). */
@Composable
fun VeliaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(modifier = modifier.fillMaxWidth().heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp))
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = PurpleVelia, style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold))
            }
        }
    }
}

/** Montant signé : crédits "+" en vert, débits "−" en couleur de texte. */
@Composable
fun VeliaAmountText(amount: BigDecimal, modifier: Modifier = Modifier) {
    Text(
        text = amount.toSignedEuro(),
        modifier = modifier,
        color = if (amount.signum() > 0) GreenVelia else InkVelia,
        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
    )
}
