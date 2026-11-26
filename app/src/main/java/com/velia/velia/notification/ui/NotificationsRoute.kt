package com.velia.velia.notification.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velia.velia.core.di.veliaViewModel
import com.velia.velia.notification.data.NotificationApi
import com.velia.velia.notification.data.RemoteNotificationRepository
import com.velia.velia.notification.domain.stateflow.mutableNotificationStateFlow
import com.velia.velia.notification.domain.usecase.FilterNotificationsUseCase
import com.velia.velia.notification.domain.usecase.GetNotificationsUseCase
import com.velia.velia.notification.domain.usecase.MarkAllNotificationsReadUseCase
import com.velia.velia.notification.ui.component.NotificationsContent
import java.time.LocalDate

@Composable
fun NotificationsRoute(onBack: () -> Unit) {
    val vm = veliaViewModel { c ->
        val stateFlow = mutableNotificationStateFlow()
        val repository = RemoteNotificationRepository(c.retrofit.create(NotificationApi::class.java))
        NotificationViewModel(
            getNotifications = GetNotificationsUseCase(repository, stateFlow),
            markAllNotificationsRead = MarkAllNotificationsReadUseCase(repository, stateFlow),
            filterNotifications = FilterNotificationsUseCase(stateFlow),
            notificationStateFlow = stateFlow.asNotificationStateFlow(),
            session = c.session.asSessionStateFlow(),
        )
    }
    val load by vm.load.collectAsStateWithLifecycle()
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Box(Modifier.fillMaxSize()) {
        NotificationsContent(
            load = load,
            state = state,
            today = LocalDate.now(),
            onBack = onBack,
            onMarkAllRead = vm::markAllRead,
            onSelectFilter = vm::selectFilter,
            onSecure = vm::secure,
            onRetry = vm::refresh,
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
        )
    }
}
