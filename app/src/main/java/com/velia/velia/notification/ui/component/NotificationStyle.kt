package com.velia.velia.notification.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.velia.velia.core.format.toRelativeDay
import com.velia.velia.core.format.toTime
import com.velia.velia.core.theme.GreenSoftVelia
import com.velia.velia.core.theme.GreenVelia
import com.velia.velia.core.theme.OrangeSoftVelia
import com.velia.velia.core.theme.OrangeVelia
import com.velia.velia.core.theme.PurpleSoftVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.notification.domain.model.Notification
import com.velia.velia.notification.domain.model.NotificationType
import java.time.LocalDate

internal val UnreadBackground = Color(0xFFF8F1FB)

data class NotificationStyle(val icon: ImageVector, val tint: Color, val background: Color)

private val Green = GreenVelia to GreenSoftVelia
private val Orange = OrangeVelia to OrangeSoftVelia
private val Purple = PurpleVelia to PurpleSoftVelia

private fun style(icon: ImageVector, colors: Pair<Color, Color>) = NotificationStyle(icon, colors.first, colors.second)

fun Notification.style(): NotificationStyle {
    val lowerTitle = title.lowercase()
    return when {
        "reçu" in lowerTitle -> style(Icons.Rounded.SouthWest, Green)
        "envoyé" in lowerTitle -> style(Icons.Rounded.NorthEast, Purple)
        "budget" in lowerTitle || "dépass" in lowerTitle -> style(Icons.Rounded.WarningAmber, Orange)
        "relevé" in lowerTitle -> style(Icons.Outlined.Description, Purple)
        "plafond" in lowerTitle || "carte" in lowerTitle -> style(Icons.Outlined.CreditCard, Purple)
        "connexion" in lowerTitle -> style(Icons.Outlined.VerifiedUser, Purple)
        type == NotificationType.SECURITY -> style(Icons.Outlined.Shield, Purple)
        else -> style(Icons.Outlined.NotificationsNone, Purple)
    }
}

fun Notification.timeLabel(today: LocalDate): String {
    val day = date.toLocalDate()
    return if (day == today) date.toTime() else day.toRelativeDay(today)
}
