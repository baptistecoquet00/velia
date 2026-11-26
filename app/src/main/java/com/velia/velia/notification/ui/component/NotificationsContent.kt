package com.velia.velia.notification.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaError
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.component.VeliaHeaderTitle
import com.velia.velia.core.component.VeliaLoading
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.PurpleSoftVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.core.ui.LoadState
import com.velia.velia.notification.domain.model.Notification
import com.velia.velia.notification.domain.model.NotificationFilter
import com.velia.velia.notification.domain.model.NotificationState
import java.time.LocalDate

@Composable
fun NotificationsContent(
    load: LoadState<Unit>,
    state: NotificationState,
    today: LocalDate,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onSelectFilter: (NotificationFilter) -> Unit,
    onSecure: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().background(Color.White)) {
        NotificationsHeader(
            filter = state.filter,
            canMarkAllRead = load is LoadState.Success && state.hasUnread,
            onBack = onBack,
            onMarkAllRead = onMarkAllRead,
            onSelectFilter = onSelectFilter,
        )
        when (load) {
            LoadState.Loading -> VeliaLoading()
            is LoadState.Error -> VeliaError(load.message, onRetry)
            is LoadState.Success ->
                if (state.visible.isEmpty()) NotificationsEmpty(state.filter)
                else NotificationsList(state, today, onSecure)
        }
    }
}

@Composable
private fun NotificationsHeader(
    filter: NotificationFilter,
    canMarkAllRead: Boolean,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onSelectFilter: (NotificationFilter) -> Unit,
) {
    VeliaHeader(
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        VeliaHeaderTitle(
            title = "Notifications",
            onBack = onBack,
            actions = {
                TextButton(
                    onClick = onMarkAllRead,
                    enabled = canMarkAllRead,
                    modifier = Modifier.heightIn(min = 44.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    Text(
                        text = "Tout lire",
                        color = Color.White.copy(alpha = if (canMarkAllRead) 1f else 0.5f),
                        fontFamily = Manrope,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
        )
        NotificationFilterChips(selected = filter, onSelect = onSelectFilter)
    }
}

@Composable
private fun NotificationsList(state: NotificationState, today: LocalDate, onSecure: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 24.dp),
    ) {
        val newNotifications = state.newNotifications
        val earlierNotifications = state.earlierNotifications
        if (newNotifications.isNotEmpty()) {
            section("new", "Nouvelles", 14.dp, newNotifications, today, onSecure, unread = true)
        }
        if (earlierNotifications.isNotEmpty()) {
            val top = if (newNotifications.isNotEmpty()) 20.dp else 14.dp
            section("earlier", "Plus tôt", top, earlierNotifications, today, onSecure, unread = false)
        }
        item { Spacer(Modifier.navigationBarsPadding()) }
    }
}

private fun LazyListScope.section(
    key: String,
    title: String,
    topPadding: Dp,
    notifications: List<Notification>,
    today: LocalDate,
    onSecure: () -> Unit,
    unread: Boolean,
) {
    item(key = key) { NotificationSectionTitle(title, topPadding) }
    itemsIndexed(notifications, key = { _, it -> it.id }) { index, notification ->
        NotificationRow(
            notification = notification,
            today = today,
            onSecure = onSecure,
            modifier = if (unread && index > 0) Modifier.padding(top = 4.dp) else Modifier,
            showDivider = !unread && index < notifications.lastIndex,
        )
    }
}

@Composable
private fun NotificationSectionTitle(title: String, topPadding: Dp) {
    Text(
        text = title.uppercase(),
        modifier = Modifier
            .padding(start = 14.dp, end = 14.dp, top = topPadding, bottom = 6.dp)
            .semantics { heading() },
        color = MutedVelia,
        fontFamily = Manrope,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp,
    )
}

@Composable
private fun NotificationsEmpty(filter: NotificationFilter) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier.size(64.dp).clip(CircleShape).background(PurpleSoftVelia),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.NotificationsNone, contentDescription = null, tint = PurpleVelia, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.size(4.dp))
        Text(
            text = when (filter) {
                NotificationFilter.ALL -> "Aucune notification"
                NotificationFilter.OPERATIONS -> "Aucune notification d'opération"
                NotificationFilter.SECURITY -> "Aucune alerte de sécurité"
            },
            color = InkVelia,
            fontFamily = Manrope,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Vous êtes à jour. Nous vous préviendrons ici.",
            color = MutedVelia,
            fontFamily = Manrope,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun NotificationsContentPreview() {
    VeliaTheme {
        NotificationsContent(
            load = LoadState.Success(Unit),
            state = NotificationState(previewNotifications),
            today = previewToday,
            onBack = {},
            onMarkAllRead = {},
            onSelectFilter = {},
            onSecure = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 600)
@Composable
private fun NotificationsContentEmptyPreview() {
    VeliaTheme {
        NotificationsContent(
            load = LoadState.Success(Unit),
            state = NotificationState(filter = NotificationFilter.SECURITY),
            today = previewToday,
            onBack = {},
            onMarkAllRead = {},
            onSelectFilter = {},
            onSecure = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 400)
@Composable
private fun NotificationsContentLoadingPreview() {
    VeliaTheme {
        NotificationsContent(LoadState.Loading, NotificationState(), previewToday, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 400)
@Composable
private fun NotificationsContentErrorPreview() {
    VeliaTheme {
        NotificationsContent(
            LoadState.Error("Serveur injoignable. Vérifiez votre connexion."),
            NotificationState(),
            previewToday,
            {}, {}, {}, {}, {},
        )
    }
}
