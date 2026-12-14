package com.velia.velia.transfer.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velia.velia.account.data.AccountApi
import com.velia.velia.account.data.RemoteAccountRepository
import com.velia.velia.core.di.veliaViewModel
import com.velia.velia.transfer.data.RemoteTransferRepository
import com.velia.velia.transfer.data.TransferApi
import com.velia.velia.transfer.domain.usecase.LoadTransferFormUseCase
import com.velia.velia.transfer.domain.usecase.SendTransferUseCase
import com.velia.velia.transfer.ui.component.TransferContent
import kotlinx.coroutines.launch

@Composable
fun TransferRoute(onTransferSent: (transferId: Int) -> Unit) {
    val vm = veliaViewModel { c ->
        val transferRepository = RemoteTransferRepository(c.retrofit.create(TransferApi::class.java))
        TransferViewModel(
            loadTransferForm = LoadTransferFormUseCase(RemoteAccountRepository(c.retrofit.create(AccountApi::class.java)), transferRepository),
            sendTransfer = SendTransferUseCase(transferRepository),
            session = c.session.asSessionStateFlow(),
        )
    }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val currentOnTransferSent by rememberUpdatedState(onTransferSent)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(vm) {
        vm.sent.collect { currentOnTransferSent(it) }
    }

    Box(Modifier.fillMaxSize()) {
        TransferContent(
            state = state,
            onBeneficiarySelected = vm::onBeneficiarySelected,
            onAddBeneficiary = { scope.launch { snackbarHostState.showSnackbar("Bientôt disponible") } },
            onAmountChange = vm::onAmountChange,
            onReasonChange = vm::onReasonChange,
            onInstantChange = vm::onInstantChange,
            onSubmit = vm::onSubmit,
            onSecretCodeChange = vm::onSecretCodeChange,
            onSecretCodeConfirm = vm::onSecretCodeConfirm,
            onSecretCodeDismiss = vm::onSecretCodeDismiss,
            onRetry = vm::load,
        )
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }
}
