package com.velia.velia.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector

object VeliaRoutes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val CARDS = "cards"
    const val TRANSFER = "transfer"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val BUDGET = "budget"
    const val NOTIFICATIONS = "notifications"
    const val TRANSFER_CONFIRMATION = "transfer/confirmation/{virementId}"

    fun transferConfirmation(virementId: Int) = "transfer/confirmation/$virementId"
}

/** Les 5 onglets fixes de la barre de navigation (écrans 2 à 6). */
enum class VeliaTab(val route: String, val label: String, val icon: ImageVector) {
    HOME(VeliaRoutes.HOME, "Accueil", Icons.Rounded.Home),
    CARDS(VeliaRoutes.CARDS, "Cartes", Icons.Rounded.CreditCard),
    TRANSFER(VeliaRoutes.TRANSFER, "Virer", Icons.AutoMirrored.Rounded.Send),
    HISTORY(VeliaRoutes.HISTORY, "Historique", Icons.AutoMirrored.Rounded.ReceiptLong),
    PROFILE(VeliaRoutes.PROFILE, "Profil", Icons.Rounded.Person),
}
