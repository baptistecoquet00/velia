package com.velia.velia.user.ui

import androidx.compose.runtime.Composable
import com.velia.velia.core.navigation.PlaceholderScreen

/** Point d'entrée de l'écran, appelé par VeliaNavHost. Signature figée : ne pas la changer. */
@Composable
fun ProfileRoute(onOpenNotifications: () -> Unit, onLoggedOut: () -> Unit) {
    PlaceholderScreen("Profil")
}
