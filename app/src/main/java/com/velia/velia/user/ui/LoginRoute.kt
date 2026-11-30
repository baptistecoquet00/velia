package com.velia.velia.user.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velia.velia.core.di.veliaViewModel
import com.velia.velia.user.data.RemoteUserRepository
import com.velia.velia.user.data.UserApi
import com.velia.velia.user.domain.usecase.LoginUseCase
import com.velia.velia.user.ui.component.LoginContent
import kotlinx.coroutines.launch

@Composable
fun LoginRoute(onLoggedIn: () -> Unit, onOpenAccount: () -> Unit) {
    val vm = veliaViewModel { c ->
        LoginViewModel(LoginUseCase(RemoteUserRepository(c.retrofit.create(UserApi::class.java)), c.session))
    }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val currentOnLoggedIn by rememberUpdatedState(onLoggedIn)
    val comingSoon: () -> Unit = {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("Bientôt disponible")
        }
    }

    LaunchedEffect(state.loggedIn) {
        if (state.loggedIn) {
            vm.onLoggedInHandled()
            currentOnLoggedIn()
        }
    }

    Box(Modifier.fillMaxSize()) {
        LoginContent(
            form = state.form,
            submitting = state.submitting,
            error = state.error,
            onClientIdChange = vm::onClientIdChange,
            onSecretCodeChange = vm::onSecretCodeChange,
            onRememberMeChange = vm::onRememberMeChange,
            onForgotCode = comingSoon,
            onSubmit = vm::submit,
            onFaceId = comingSoon,
            onOpenAccount = onOpenAccount,
        )
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())
    }
}
