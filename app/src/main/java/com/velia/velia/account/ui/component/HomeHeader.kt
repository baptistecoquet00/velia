package com.velia.velia.account.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.account.domain.model.Account
import com.velia.velia.core.component.VeliaAvatar
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.component.VeliaHeaderIconButton
import com.velia.velia.core.format.maskedIban
import com.velia.velia.core.format.toEuro
import com.velia.velia.core.session.Session
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.OnHeaderMutedVelia
import com.velia.velia.core.theme.VeliaTheme

@Composable
fun HomeHeader(
    session: Session?,
    mainAccount: Account?,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    VeliaHeader(
        modifier = modifier,
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                VeliaAvatar(
                    firstName = session?.firstName.orEmpty(),
                    lastName = session?.lastName.orEmpty(),
                    size = 44.dp,
                    background = Color.White.copy(alpha = 0.2f),
                    contentColor = Color.White,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Bonjour,", color = OnHeaderMutedVelia, style = headerStyle(13, FontWeight.Normal))
                    Text(
                        text = listOfNotNull(session?.firstName, session?.lastName).joinToString(" "),
                        style = headerStyle(17, FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }
            VeliaHeaderIconButton(Icons.Outlined.Notifications, "Notifications", onOpenNotifications)
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Solde total", color = OnHeaderMutedVelia, style = headerStyle(14, FontWeight.Normal))
            Text(
                text = mainAccount?.balance?.toEuro() ?: "—",
                style = headerStyle(38, FontWeight.ExtraBold).copy(letterSpacing = (-1).sp),
            )
            if (mainAccount != null) {
                Text(
                    text = "${mainAccount.label} · ${mainAccount.iban.maskedIban()}",
                    color = OnHeaderMutedVelia,
                    style = headerStyle(13, FontWeight.Normal),
                )
            }
        }
    }
}

private fun headerStyle(size: Int, weight: FontWeight) =
    TextStyle(fontFamily = Manrope, fontSize = size.sp, fontWeight = weight)

@Preview
@Composable
private fun HomeHeaderPreview() {
    VeliaTheme {
        HomeHeader(session = PreviewSession, mainAccount = PreviewAccounts.first(), onOpenNotifications = {})
    }
}
