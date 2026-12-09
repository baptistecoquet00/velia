package com.velia.velia.operation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.format.toShortMonth
import com.velia.velia.core.format.toSignedEuro
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.operation.domain.model.MonthlySummary

@Composable
fun HistoryHeader(
    query: String,
    summary: MonthlySummary,
    showAmounts: Boolean,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    VeliaHeader(modifier = modifier) {
        Text(
            text = "Historique",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 24.sp),
        )
        HistorySearchField(query = query, onQueryChange = onQueryChange)
        val month = summary.month.atDay(1).toShortMonth()
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryTile(
                label = "Dépenses · $month",
                amount = if (showAmounts) summary.expenses.negate().toSignedEuro() else "—",
                modifier = Modifier.weight(1f),
            )
            SummaryTile(
                label = "Revenus · $month",
                amount = if (showAmounts) summary.income.toSignedEuro() else "—",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun HistorySearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, color = InkVelia)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(Color.White, RoundedCornerShape(14.dp))
            .padding(start = 14.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = MutedVelia, modifier = Modifier.size(20.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = "Rechercher une opération" },
            singleLine = true,
            textStyle = textStyle,
            cursorBrush = SolidColor(PurpleVelia),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) Text("Rechercher une opération", style = textStyle, color = MutedVelia)
                    inner()
                }
            },
        )
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Effacer la recherche", tint = MutedVelia, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun SummaryTile(label: String, amount: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(label, color = HeaderTileLabel, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp))
        Text(amount, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp))
    }
}

@Preview
@Composable
private fun HistoryHeaderPreview() {
    VeliaTheme {
        HistoryHeader(query = "", summary = OperationPreviewData.history().summary, showAmounts = true, onQueryChange = {})
    }
}
