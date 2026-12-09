package com.velia.velia.operation.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.velia.velia.core.format.toEuro
import com.velia.velia.core.theme.GreenSoftVelia
import com.velia.velia.core.theme.GreenVelia
import com.velia.velia.core.theme.PinkVelia
import com.velia.velia.core.theme.PurpleDarkVelia
import com.velia.velia.core.theme.PurpleLightVelia
import com.velia.velia.core.theme.PurpleSoftVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationFilter
import com.velia.velia.operation.domain.model.OperationType
import java.math.BigDecimal

internal val HeaderTileLabel = Color(0xFFF7EEFB)
internal val ProgressTrack = Color(0xFFF1E9F5)
internal val InfoCardBackground = Color(0xFFF8F1FB)

private val DeepPurple = Color(0xFF4A1763)
private val LightPink = Color(0xFFF3D2FB)

private val categoryColors = mapOf(
    "logement" to DeepPurple,
    "courses" to PurpleVelia,
    "loisirs" to PinkVelia,
    "transport" to LightPink,
)

private val fallbackColors = listOf(DeepPurple, PurpleVelia, PinkVelia, LightPink, PurpleLightVelia, PurpleDarkVelia)

internal fun categoryColor(category: String, index: Int): Color =
    categoryColors[category.lowercase()] ?: fallbackColors[index % fallbackColors.size]

internal val OperationFilter.displayName: String
    get() = when (this) {
        OperationFilter.ALL -> "Tout"
        OperationFilter.EXPENSES -> "Dépenses"
        OperationFilter.INCOME -> "Revenus"
        OperationFilter.TRANSFERS -> "Virements"
    }

internal fun Operation.subtitle(): String =
    if (label.startsWith("Carte")) "$category · $label" else label

internal data class OperationBadge(val icon: ImageVector, val background: Color, val tint: Color)

internal fun Operation.badge(accountId: Int?): OperationBadge {
    val incoming = accountId != null && signedFor(accountId).signum() > 0
    if (incoming) return OperationBadge(Icons.Rounded.SouthWest, GreenSoftVelia, GreenVelia)
    val icon = when {
        type == OperationType.TRANSFER -> Icons.Rounded.NorthEast
        label.startsWith("Prélèvement") -> Icons.AutoMirrored.Rounded.Notes
        category.equals("Courses", ignoreCase = true) -> Icons.Rounded.ShoppingBag
        category.equals("Transport", ignoreCase = true) -> Icons.Rounded.DirectionsCar
        category.equals("Logement", ignoreCase = true) -> Icons.Rounded.Home
        category.equals("Loisirs", ignoreCase = true) -> Icons.Rounded.Movie
        else -> Icons.Rounded.Payments
    }
    return OperationBadge(icon, PurpleSoftVelia, PurpleVelia)
}

internal fun BigDecimal.toCompactEuro(): String =
    if (stripTrailingZeros().scale() <= 0) toEuro(0) else toEuro()
