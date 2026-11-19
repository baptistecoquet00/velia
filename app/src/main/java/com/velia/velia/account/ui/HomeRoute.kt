package com.velia.velia.account.ui

import androidx.compose.runtime.Composable
import com.velia.velia.core.navigation.PlaceholderScreen

/** Point d'entrée de l'écran, appelé par VeliaNavHost. Signature figée : ne pas la changer. */
@Composable
fun HomeRoute(onOpenHistory: () -> Unit, onOpenTransfer: () -> Unit, onOpenBudget: () -> Unit, onOpenNotifications: () -> Unit, onOpenCards: () -> Unit) {
    PlaceholderScreen("Accueil")
}
