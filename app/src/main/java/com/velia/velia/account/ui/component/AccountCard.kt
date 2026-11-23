package com.velia.velia.account.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.account.domain.model.Account
import com.velia.velia.core.format.toEuro
import com.velia.velia.core.theme.DividerVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.VeliaTheme

@Composable
fun AccountCard(account: Account, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .width(165.dp)
            .border(1.5.dp, DividerVelia, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = account.label,
            color = MutedVelia,
            maxLines = 1,
            style = TextStyle(fontFamily = Manrope, fontSize = 13.sp),
        )
        Text(
            text = account.balance.toEuro(),
            color = InkVelia,
            maxLines = 1,
            style = TextStyle(fontFamily = Manrope, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AccountCardPreview() {
    VeliaTheme {
        AccountCard(PreviewAccounts[1], Modifier.padding(16.dp))
    }
}
