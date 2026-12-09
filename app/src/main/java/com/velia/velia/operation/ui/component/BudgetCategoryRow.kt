package com.velia.velia.operation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.format.toEuro
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.OrangeSoftVelia
import com.velia.velia.core.theme.OrangeVelia
import com.velia.velia.core.theme.PinkVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.operation.domain.model.BudgetReport
import com.velia.velia.operation.domain.model.CategorySpending

private val ProgressGradient = Brush.horizontalGradient(listOf(PurpleVelia, PinkVelia))

@Composable
fun BudgetCategoryRow(category: CategorySpending, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = category.category,
                modifier = Modifier.weight(1f),
                color = InkVelia,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(category.spent.toEuro()) }
                    withStyle(SpanStyle(color = MutedVelia)) { append(" / ${category.limit.toCompactEuro()}") }
                },
                color = InkVelia,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (category.isOverrun) OrangeSoftVelia else ProgressTrack),
        ) {
            val fill = Modifier.fillMaxHeight().fillMaxWidth(category.progress).clip(RoundedCornerShape(4.dp))
            Box(if (category.isOverrun) fill.background(OrangeVelia) else fill.background(ProgressGradient))
        }
        if (category.isOverrun) {
            Text(
                text = "Budget dépassé de ${category.overrun.toEuro()}",
                color = OrangeVelia,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

@Composable
fun BudgetRemainingCard(report: BudgetReport, modifier: Modifier = Modifier) {
    val overrun = report.isOverrun
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (overrun) OrangeSoftVelia else InfoCardBackground, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = if (overrun) Icons.Rounded.WarningAmber else Icons.AutoMirrored.Rounded.TrendingUp,
            contentDescription = null,
            tint = if (overrun) OrangeVelia else PurpleVelia,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = buildAnnotatedString {
                val bold = SpanStyle(fontWeight = FontWeight.Bold)
                if (overrun) {
                    append("Vous avez dépassé votre budget mensuel de ${report.monthlyLimit.toCompactEuro()} de ")
                    withStyle(bold) { append(report.remaining.negate().toEuro()) }
                    append(".")
                } else {
                    append("Il vous reste ")
                    withStyle(bold) { append(report.remaining.toEuro()) }
                    append(" sur votre budget mensuel de ${report.monthlyLimit.toCompactEuro()}.")
                }
            },
            color = InkVelia,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 19.6.sp),
        )
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun BudgetCategoryRowPreview() {
    VeliaTheme {
        val report = OperationPreviewData.budgetState().report ?: return@VeliaTheme
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BudgetRemainingCard(report)
            report.categories.forEach { BudgetCategoryRow(it) }
        }
    }
}
