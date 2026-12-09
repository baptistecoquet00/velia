package com.velia.velia.operation.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.theme.BorderVelia
import com.velia.velia.core.theme.InkSecondaryVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.operation.domain.model.OperationFilter

@Composable
fun OperationFilterChips(
    selected: OperationFilter,
    onFilterSelected: (OperationFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OperationFilter.entries.forEach { filter ->
            FilterChip(
                label = filter.displayName,
                selected = filter == selected,
                onClick = { onFilterSelected(filter) },
            )
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.height(36.dp),
        shape = CircleShape,
        color = if (selected) PurpleVelia else Color.White,
        contentColor = if (selected) Color.White else InkSecondaryVelia,
        border = if (selected) null else BorderStroke(1.5.dp, BorderVelia),
    ) {
        Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                ),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OperationFilterChipsPreview() {
    VeliaTheme {
        OperationFilterChips(selected = OperationFilter.ALL, onFilterSelected = {})
    }
}
