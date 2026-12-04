package com.velia.velia.card.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.format.toEuro
import com.velia.velia.core.theme.DividerVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.PinkVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import java.math.BigDecimal

private val TrackColor = Color(0xFFF1E9F5)
private val ProgressGradient = Brush.horizontalGradient(listOf(PurpleVelia, PinkVelia))
private val BoxShape = RoundedCornerShape(18.dp)
private val BarShape = RoundedCornerShape(4.dp)

@Composable
fun SpendingLimitCard(
    spentAmount: BigDecimal,
    spendingLimit: BigDecimal,
    ratio: Float,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, DividerVelia, BoxShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val bodyStyle = MaterialTheme.typography.bodyMedium
        Row(Modifier.fillMaxWidth()) {
            Text("Plafond de paiement", modifier = Modifier.weight(1f), color = InkVelia, style = bodyStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold))
            Text("30 jours", color = MutedVelia, style = bodyStyle.copy(fontSize = 14.sp))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(BarShape)
                .background(TrackColor)
                .semantics { progressBarRangeInfo = ProgressBarRangeInfo(ratio, 0f..1f) },
        ) {
            Box(
                Modifier
                    .fillMaxWidth(ratio)
                    .fillMaxHeight()
                    .clip(BarShape)
                    .background(ProgressGradient),
            )
        }
        Row(Modifier.fillMaxWidth()) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = InkVelia, fontWeight = FontWeight.Bold)) { append(spentAmount.toEuro(0)) }
                    append(" utilisés")
                },
                modifier = Modifier.weight(1f),
                color = MutedVelia,
                style = bodyStyle.copy(fontSize = 13.sp),
            )
            Text("sur ${spendingLimit.toEuro(0)}", color = MutedVelia, style = bodyStyle.copy(fontSize = 13.sp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SpendingLimitCardPreview() {
    VeliaTheme {
        SpendingLimitCard(BigDecimal("1140"), BigDecimal("3000"), 0.38f, Modifier.padding(24.dp))
    }
}
