package com.velia.velia.user.ui

import androidx.compose.runtime.Composable
import com.velia.velia.core.navigation.PlaceholderScreen

@Composable
fun LoginRoute(onLoggedIn: () -> Unit, onOpenAccount: () -> Unit) {
    PlaceholderScreen("Connexion")
}
