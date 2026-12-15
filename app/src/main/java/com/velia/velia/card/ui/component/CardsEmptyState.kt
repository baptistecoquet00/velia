package com.velia.velia.card.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreditCardOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaPrimaryButton
import com.velia.velia.core.theme.DividerVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.PurpleSoftVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.core.theme.White

@Composable
fun CardsEmptyState(onOrderCard: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .background(White, RoundedCornerShape(22.dp))
            .border(1.dp, DividerVelia, RoundedCornerShape(22.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(64.dp).background(PurpleSoftVelia, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.CreditCardOff, contentDescription = null, tint = PurpleVelia, modifier = Modifier.size(30.dp))
        }
        Text(
            "Aucune carte pour le moment",
            color = InkVelia,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp),
            textAlign = TextAlign.Center,
        )
        Text(
            "Commandez votre carte Velia pour payer en magasin, en ligne et à l'étranger.",
            color = MutedVelia,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        VeliaPrimaryButton("Commander une carte", onOrderCard, Modifier.padding(top = 8.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun CardsEmptyStatePreview() {
    VeliaTheme { CardsEmptyState(onOrderCard = {}) }
}
