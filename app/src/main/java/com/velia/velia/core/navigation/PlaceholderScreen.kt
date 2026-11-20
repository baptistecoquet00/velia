package com.velia.velia.core.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.component.VeliaHeaderTitle

@Composable
fun PlaceholderScreen(title: String) {
    Column(Modifier.fillMaxSize()) {
        VeliaHeader { VeliaHeaderTitle(title) }
    }
}
