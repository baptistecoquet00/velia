package com.velia.velia.notification.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.notification.domain.model.NotificationFilter

val NotificationFilter.label: String
    get() = when (this) {
        NotificationFilter.ALL -> "Toutes"
        NotificationFilter.OPERATIONS -> "Opérations"
        NotificationFilter.SECURITY -> "Sécurité"
    }

private val PillShape = RoundedCornerShape(99.dp)

@Composable
fun NotificationFilterChips(
    selected: NotificationFilter,
    onSelect: (NotificationFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NotificationFilter.entries.forEach { filter ->
            NotificationFilterChip(filter.label, filter == selected, onClick = { onSelect(filter) })
        }
    }
}

@Composable
private fun NotificationFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(44.dp)
            .clip(PillShape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .height(36.dp)
                .clip(PillShape)
                .background(if (selected) Color.White else Color.White.copy(alpha = 0.2f))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                color = if (selected) PurpleVelia else Color.White,
                fontFamily = Manrope,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            )
        }
    }
}

@Preview
@Composable
private fun NotificationFilterChipsPreview() {
    VeliaTheme {
        VeliaHeader { NotificationFilterChips(NotificationFilter.ALL, onSelect = {}) }
    }
}
