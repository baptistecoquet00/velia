package com.velia.velia.operation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.format.toSignedEuro
import com.velia.velia.core.theme.GreenVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.SurfaceVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.operation.domain.model.Operation

@Composable
fun DayHeader(label: String, topPadding: Dp, modifier: Modifier = Modifier) {
    Text(
        text = label.uppercase(),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = topPadding, bottom = 4.dp)
            .semantics { heading() },
        color = MutedVelia,
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
    )
}

@Composable
fun OperationRow(operation: Operation, accountId: Int?, showDivider: Boolean, modifier: Modifier = Modifier) {
    val badge = operation.badge(accountId)
    val signed = if (accountId != null) operation.signedFor(accountId) else operation.amount
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(44.dp).background(badge.background, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(badge.icon, contentDescription = null, tint = badge.tint, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = operation.name,
                    color = InkVelia,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = operation.subtitle(),
                    color = MutedVelia,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                )
            }
            Text(
                text = signed.toSignedEuro(),
                color = if (signed.signum() > 0) GreenVelia else InkVelia,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
            )
        }
        if (showDivider) HorizontalDivider(thickness = 1.dp, color = SurfaceVelia)
    }
}

@Preview(showBackground = true)
@Composable
private fun OperationRowPreview() {
    VeliaTheme {
        Column(Modifier.padding(horizontal = 24.dp)) {
            DayHeader("Hier", topPadding = 12.dp)
            OperationPreviewData.operations.take(4).forEachIndexed { index, operation ->
                OperationRow(operation, OperationPreviewData.ACCOUNT_ID, showDivider = index < 3)
            }
        }
    }
}
