package com.velia.velia.account.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaAmountText
import com.velia.velia.core.format.toRelativeDay
import com.velia.velia.core.theme.GreenSoftVelia
import com.velia.velia.core.theme.GreenVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.PurpleSoftVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.operation.domain.model.Operation
import java.time.LocalDate

@Composable
fun OperationRow(
    operation: Operation,
    accountId: Int,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val amount = operation.signedFor(accountId)
    val credit = amount.signum() > 0
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(if (credit) GreenSoftVelia else PurpleSoftVelia, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = categoryIcon(operation.category),
                contentDescription = null,
                tint = if (credit) GreenVelia else PurpleVelia,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = operation.name,
                color = InkVelia,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFamily = Manrope, fontSize = 15.sp, fontWeight = FontWeight.Bold),
            )
            Text(
                text = "${operation.category} · ${operation.date.toLocalDate().toRelativeDay(today)}",
                color = MutedVelia,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFamily = Manrope, fontSize = 13.sp),
            )
        }
        VeliaAmountText(amount)
    }
}

private fun categoryIcon(category: String): ImageVector = when (category.lowercase()) {
    "courses" -> Icons.Rounded.ShoppingBag
    "transport" -> Icons.Rounded.DirectionsCar
    "logement" -> Icons.Rounded.Home
    "loisirs" -> Icons.Rounded.SportsEsports
    "restaurant", "restaurants", "alimentation" -> Icons.Rounded.Restaurant
    "santé", "sante" -> Icons.Rounded.LocalHospital
    "salaire" -> Icons.Rounded.AccountBalance
    "virement" -> Icons.Rounded.SwapHoriz
    else -> Icons.AutoMirrored.Rounded.ReceiptLong
}

@Preview(showBackground = true)
@Composable
private fun OperationRowPreview() {
    VeliaTheme {
        Column(Modifier.padding(horizontal = 24.dp)) {
            PreviewOperations.forEach { OperationRow(it, PreviewAccounts.first().id, today = PreviewToday) }
        }
    }
}
