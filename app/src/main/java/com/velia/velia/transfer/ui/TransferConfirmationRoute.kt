package com.velia.velia.transfer.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velia.velia.core.di.veliaViewModel
import com.velia.velia.transfer.data.RemoteTransferRepository
import com.velia.velia.transfer.data.TransferApi
import com.velia.velia.transfer.domain.usecase.GetTransferUseCase
import com.velia.velia.transfer.ui.component.TransferConfirmationContent
import kotlinx.coroutines.launch

@Composable
fun TransferConfirmationRoute(transferId: Int, onBackHome: () -> Unit) {
    val vm = veliaViewModel(key = "transfer-confirmation-$transferId") { c ->
        TransferConfirmationViewModel(
            getTransfer = GetTransferUseCase(RemoteTransferRepository(c.retrofit.create(TransferApi::class.java))),
            transferId = transferId,
        )
    }
    val transfer by vm.transfer.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) {
        TransferConfirmationContent(
            state = transfer,
            onDownloadReceipt = { scope.launch { snackbarHostState.showSnackbar("Bientôt disponible") } },
            onBackHome = onBackHome,
            onRetry = vm::load,
        )
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp))
    }
}
