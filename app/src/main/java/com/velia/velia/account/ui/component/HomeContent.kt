package com.velia.velia.account.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.account.domain.model.Home
import com.velia.velia.core.component.VeliaError
import com.velia.velia.core.component.VeliaLoading
import com.velia.velia.core.component.VeliaSectionHeader
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.core.theme.White
import java.time.LocalDate

@Composable
fun HomeContent(
    home: Home,
    onOpenNotifications: () -> Unit,
    onSend: () -> Unit,
    onReceive: () -> Unit,
    onBills: () -> Unit,
    onSavings: () -> Unit,
    onSeeAllAccounts: () -> Unit,
    onOpenHistory: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(White)
            .verticalScroll(rememberScrollState()),
    ) {
        HomeHeader(session = home.session, mainAccount = home.mainAccount, onOpenNotifications = onOpenNotifications)
        HomeQuickActions(
            onSend = onSend,
            onReceive = onReceive,
            onBills = onBills,
            onSavings = onSavings,
            modifier = Modifier.overlapPrevious(56.dp).padding(horizontal = 20.dp),
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when {
                home.error != null -> VeliaError(home.error, onRetry)
                home.loading && home.accounts.isEmpty() -> VeliaLoading()
                else -> {
                    VeliaSectionHeader("Mes comptes", actionLabel = "Tout voir", onAction = onSeeAllAccounts)
                    OtherAccounts(home)
                    Spacer(Modifier.height(8.dp))
                    VeliaSectionHeader("Dernières opérations", actionLabel = "Historique", onAction = onOpenHistory)
                    RecentOperations(home, today)
                }
            }
        }
    }
}

@Composable
private fun OtherAccounts(home: Home) {
    val accounts = home.otherAccounts
    if (accounts.isEmpty()) {
        EmptyText("Aucun autre compte")
    } else {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            accounts.forEach { AccountCard(it) }
        }
    }
}

@Composable
private fun RecentOperations(home: Home, today: LocalDate) {
    val mainAccount = home.mainAccount
    if (mainAccount == null || home.recentOperations.isEmpty()) {
        EmptyText("Aucune opération récente")
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            home.recentOperations.forEach { OperationRow(it, mainAccount.id, today = today) }
        }
    }
}

@Composable
private fun EmptyText(text: String) {
    Text(text, color = MutedVelia, style = TextStyle(fontFamily = Manrope, fontSize = 14.sp))
}

private fun Modifier.overlapPrevious(overlap: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val offset = overlap.roundToPx()
    layout(placeable.width, (placeable.height - offset).coerceAtLeast(0)) {
        placeable.place(0, -offset)
    }
}

@Preview(heightDp = 844, widthDp = 390)
@Composable
private fun HomeContentPreview() {
    VeliaTheme {
        HomeContent(PreviewHome, {}, {}, {}, {}, {}, {}, {}, {}, today = PreviewToday)
    }
}

@Preview(heightDp = 844, widthDp = 390)
@Composable
private fun HomeContentLoadingPreview() {
    VeliaTheme {
        HomeContent(Home(session = PreviewSession, loading = true), {}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(heightDp = 844, widthDp = 390)
@Composable
private fun HomeContentErrorPreview() {
    VeliaTheme {
        HomeContent(Home(session = PreviewSession, error = "Serveur injoignable. Vérifiez votre connexion."), {}, {}, {}, {}, {}, {}, {}, {})
    }
}
