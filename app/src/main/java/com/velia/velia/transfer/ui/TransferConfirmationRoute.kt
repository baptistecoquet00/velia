package com.velia.velia.transfer.ui

import androidx.compose.runtime.Composable
import com.velia.velia.core.navigation.PlaceholderScreen

/** Point d'entrée de l'écran, appelé par VeliaNavHost. Signature figée : ne pas la changer. */
@Composable
fun TransferConfirmationRoute(virementId: Int, onBackHome: () -> Unit) {
    PlaceholderScreen("Virement envoyé")
}
