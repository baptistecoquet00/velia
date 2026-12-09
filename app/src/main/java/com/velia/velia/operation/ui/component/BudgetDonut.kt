package com.velia.velia.operation.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.format.toEuro
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.operation.domain.model.BudgetReport
import kotlin.math.PI

private const val SEGMENT_GAP_DP = 2f

@Composable
fun BudgetDonut(report: BudgetReport, modifier: Modifier = Modifier) {
    val segments = report.categories.mapIndexedNotNull { index, category ->
        val fraction = if (report.totalSpent.signum() > 0) category.spent.toFloat() / report.totalSpent.toFloat() else 0f
        if (fraction > 0f) categoryColor(category.category, index) to fraction else null
    }
    val description = report.categories.joinToString(", ") { "${it.category} ${it.share} %" }
    Box(
        modifier = modifier
            .size(150.dp)
            .semantics { contentDescription = "Répartition des dépenses : $description" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val strokeWidth = 18.dp.toPx()
            val radius = 60.dp.toPx()
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2, radius * 2)
            val stroke = Stroke(width = strokeWidth)
            drawCircle(color = ProgressTrack, radius = radius, style = stroke)
            val gap = if (segments.size > 1) SEGMENT_GAP_DP.dp.toPx() / (2f * PI.toFloat() * radius) * 360f else 0f
            var start = -90f
            segments.forEach { (color, fraction) ->
                val sweep = fraction * 360f
                drawArc(
                    color = color,
                    startAngle = start,
                    sweepAngle = (sweep - gap).coerceAtLeast(0.5f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke,
                )
                start += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Dépensé", color = MutedVelia, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp))
            Text(
                text = report.totalSpent.toEuro(0),
                color = InkVelia,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold),
            )
        }
    }
}

@Composable
fun BudgetLegend(report: BudgetReport, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        report.categories.forEachIndexed { index, category ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(10.dp).background(categoryColor(category.category, index), RoundedCornerShape(3.dp)))
                Text(
                    text = category.category,
                    modifier = Modifier.weight(1f),
                    color = InkVelia,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                )
                Text(
                    text = "${category.share}\u00A0%",
                    color = InkVelia,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
fun BudgetOverview(report: BudgetReport, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        BudgetDonut(report)
        BudgetLegend(report, Modifier.weight(1f))
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun BudgetOverviewPreview() {
    VeliaTheme {
        OperationPreviewData.budgetState().report?.let { BudgetOverview(it) }
    }
}
