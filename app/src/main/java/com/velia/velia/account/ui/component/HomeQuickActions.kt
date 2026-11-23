package com.velia.velia.account.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.PurpleSoftVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.core.theme.White

private val CardShape = RoundedCornerShape(20.dp)
private val ShadowColor = Color(0x1F3C1450)

@Composable
fun HomeQuickActions(
    onSend: () -> Unit,
    onReceive: () -> Unit,
    onBills: () -> Unit,
    onSavings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 14.dp, shape = CardShape, ambientColor = ShadowColor, spotColor = ShadowColor)
            .background(White, CardShape)
            .padding(horizontal = 12.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        QuickAction(Icons.Rounded.NorthEast, "Envoyer", onSend, Modifier.weight(1f))
        QuickAction(Icons.Rounded.SouthWest, "Recevoir", onReceive, Modifier.weight(1f))
        QuickAction(Icons.AutoMirrored.Rounded.Notes, "Factures", onBills, Modifier.weight(1f))
        QuickAction(Icons.Rounded.Savings, "Épargne", onSavings, Modifier.weight(1f))
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(PurpleSoftVelia, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = PurpleVelia, modifier = Modifier.size(22.dp))
        }
        Text(
            text = label,
            color = InkVelia,
            style = TextStyle(fontFamily = Manrope, fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF3EEF6)
@Composable
private fun HomeQuickActionsPreview() {
    VeliaTheme {
        HomeQuickActions({}, {}, {}, {}, Modifier.padding(20.dp))
    }
}
