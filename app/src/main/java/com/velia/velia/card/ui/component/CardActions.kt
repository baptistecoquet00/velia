package com.velia.velia.card.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.theme.DividerVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme

private val ActionShape = RoundedCornerShape(16.dp)

@Composable
fun CardActions(
    blocked: Boolean,
    onBlockClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRevealCode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CardActionButton(
            icon = if (blocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
            label = if (blocked) "Débloquer" else "Bloquer",
            onClick = onBlockClick,
            modifier = Modifier.weight(1f),
        )
        CardActionButton(Icons.Outlined.Settings, "Réglages", onSettingsClick, Modifier.weight(1f))
        CardActionButton(Icons.Outlined.Visibility, "Voir code", onRevealCode, Modifier.weight(1f))
    }
}

@Composable
private fun CardActionButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(ActionShape)
            .border(1.5.dp, DividerVelia, ActionShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = PurpleVelia, modifier = Modifier.size(22.dp))
        Text(label, color = InkVelia, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold))
    }
}

@Preview(showBackground = true)
@Composable
private fun CardActionsPreview() {
    VeliaTheme {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CardActions(blocked = false, onBlockClick = {}, onSettingsClick = {}, onRevealCode = {})
            CardActions(blocked = true, onBlockClick = {}, onSettingsClick = {}, onRevealCode = {})
        }
    }
}
