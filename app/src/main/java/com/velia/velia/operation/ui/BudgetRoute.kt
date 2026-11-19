package com.velia.velia.operation.ui

import androidx.compose.runtime.Composable
import com.velia.velia.core.navigation.PlaceholderScreen

/** Point d'entrée de l'écran, appelé par VeliaNavHost. Signature figée : ne pas la changer. */
@Composable
fun BudgetRoute(onBack: () -> Unit) {
    PlaceholderScreen("Budget")
}
