package com.velia.velia.notification.ui.component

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.theme.InkSecondaryVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.SurfaceVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.notification.domain.model.Notification
import com.velia.velia.notification.domain.model.NotificationType
import java.time.LocalDate

@Composable
fun NotificationRow(
    notification: Notification,
    today: LocalDate,
    onSecure: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = false,
) {
    val unread = !notification.read
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (unread) Modifier.clip(RoundedCornerShape(16.dp)).background(UnreadBackground) else Modifier)
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NotificationIcon(notification)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = notification.title,
                        modifier = Modifier.weight(1f),
                        color = InkVelia,
                        fontFamily = Manrope,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = notification.timeLabel(today),
                        color = MutedVelia,
                        fontFamily = Manrope,
                        fontSize = 12.sp,
                    )
                }
                Text(
                    text = notification.message,
                    color = InkSecondaryVelia,
                    fontFamily = Manrope,
                    fontSize = 14.sp,
                    lineHeight = 19.6.sp,
                )
                if (notification.type == NotificationType.SECURITY) SecureLink(onSecure)
            }
            if (unread) {
                Box(
                    Modifier
                        .padding(top = 6.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(PurpleVelia)
                        .semantics { contentDescription = "Non lue" },
                )
            }
        }
        if (showDivider) HorizontalDivider(Modifier.padding(horizontal = 14.dp), thickness = 1.dp, color = SurfaceVelia)
    }
}

@Composable
private fun NotificationIcon(notification: Notification) {
    val style = notification.style()
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(style.background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(style.icon, contentDescription = null, tint = style.tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SecureLink(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = "Sécuriser",
            color = PurpleVelia,
            fontFamily = Manrope,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationRowUnreadPreview() {
    VeliaTheme {
        NotificationRow(previewNotifications.first(), previewToday, onSecure = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationRowSecurityPreview() {
    VeliaTheme {
        NotificationRow(previewNotifications[2], previewToday, onSecure = {}, showDivider = true)
    }
}
