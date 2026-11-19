package com.velia.velia.core.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.velia.velia.core.theme.DividerVelia
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.PurpleVelia

@Composable
fun VeliaBottomBar(selected: VeliaTab?, onSelect: (VeliaTab) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        HorizontalDivider(color = DividerVelia)
        NavigationBar(containerColor = Color.White, tonalElevation = androidx.compose.ui.unit.Dp.Hairline) {
            VeliaTab.entries.forEach { tab ->
                val active = tab == selected
                NavigationBarItem(
                    selected = active,
                    onClick = { onSelect(tab) },
                    icon = { Icon(tab.icon, contentDescription = null) },
                    label = {
                        Text(
                            tab.label,
                            style = TextStyle(fontFamily = Manrope, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold),
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PurpleVelia,
                        selectedTextColor = PurpleVelia,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = MutedVelia,
                        unselectedTextColor = MutedVelia,
                    ),
                )
            }
        }
    }
}
