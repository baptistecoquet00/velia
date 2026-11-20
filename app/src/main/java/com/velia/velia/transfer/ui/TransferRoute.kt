package com.velia.velia.transfer.ui

import androidx.compose.runtime.Composable
import com.velia.velia.core.navigation.PlaceholderScreen

@Composable
fun TransferRoute(onTransferSent: (transferId: Int) -> Unit) {
    PlaceholderScreen("Nouveau virement")
}
