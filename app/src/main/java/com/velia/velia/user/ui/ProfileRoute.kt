package com.velia.velia.user.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velia.velia.core.di.veliaViewModel
import com.velia.velia.user.data.RemoteUserRepository
import com.velia.velia.user.data.UserApi
import com.velia.velia.user.domain.usecase.GetCurrentUserUseCase
import com.velia.velia.user.domain.usecase.LogoutUseCase
import com.velia.velia.user.ui.component.ProfileContent
import kotlinx.coroutines.launch

@Composable
fun ProfileRoute(onOpenNotifications: () -> Unit, onLoggedOut: () -> Unit) {
    val vm = veliaViewModel { c ->
        ProfileViewModel(
            GetCurrentUserUseCase(RemoteUserRepository(c.retrofit.create(UserApi::class.java)), c.session),
            LogoutUseCase(c.session),
        )
    }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val comingSoon: () -> Unit = {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("Bientôt disponible")
        }
    }

    Box(Modifier.fillMaxSize()) {
        ProfileContent(
            user = state.user,
            preferences = state.preferences,
            onRetry = vm::load,
            onPersonalInfo = comingSoon,
            onStatements = comingSoon,
            onSecurity = comingSoon,
            onOpenNotifications = onOpenNotifications,
            onNotificationsChange = vm::onNotificationsChange,
            onFaceIdChange = vm::onFaceIdChange,
            onLogout = {
                vm.logout()
                onLoggedOut()
            },
        )
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}
