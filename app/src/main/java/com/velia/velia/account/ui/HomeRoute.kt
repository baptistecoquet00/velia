package com.velia.velia.account.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.velia.velia.account.data.AccountApi
import com.velia.velia.account.data.RemoteAccountRepository
import com.velia.velia.account.domain.stateflow.mutableHomeStateFlow
import com.velia.velia.account.domain.usecase.GetAccountsUseCase
import com.velia.velia.account.domain.usecase.GetMainAccountUseCase
import com.velia.velia.account.domain.usecase.GetRecentOperationsUseCase
import com.velia.velia.account.domain.usecase.LoadHomeUseCase
import com.velia.velia.account.ui.component.HomeContent
import com.velia.velia.core.di.veliaViewModel
import com.velia.velia.operation.data.OperationApi
import com.velia.velia.operation.data.RemoteOperationRepository
import kotlinx.coroutines.launch

private const val COMING_SOON = "Bientôt disponible"

@Composable
fun HomeRoute(onOpenHistory: () -> Unit, onOpenTransfer: () -> Unit, onOpenBudget: () -> Unit, onOpenNotifications: () -> Unit, onOpenCards: () -> Unit) {
    val vm = veliaViewModel { c ->
        val home = mutableHomeStateFlow()
        HomeViewModel(
            loadHome = LoadHomeUseCase(
                session = c.session.asSessionStateFlow(),
                home = home,
                getAccounts = GetAccountsUseCase(RemoteAccountRepository(c.retrofit.create(AccountApi::class.java))),
                getMainAccount = GetMainAccountUseCase(),
                getRecentOperations = GetRecentOperationsUseCase(RemoteOperationRepository(c.retrofit.create(OperationApi::class.java))),
            ),
            homeStateFlow = home.asHomeStateFlow(),
        )
    }
    val home by vm.home.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val comingSoon: () -> Unit = {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(COMING_SOON)
        }
    }

    LaunchedEffect(Unit) { vm.refresh() }

    Box(Modifier.fillMaxSize()) {
        HomeContent(
            home = home,
            onOpenNotifications = onOpenNotifications,
            onSend = onOpenTransfer,
            onReceive = comingSoon,
            onBills = comingSoon,
            onSavings = onOpenBudget,
            onSeeAllAccounts = comingSoon,
            onOpenHistory = onOpenHistory,
            onRetry = vm::refresh,
        )
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }
}
