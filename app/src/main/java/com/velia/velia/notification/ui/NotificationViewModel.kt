package com.velia.velia.notification.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.velia.velia.core.session.SessionStateFlow
import com.velia.velia.core.ui.LoadState
import com.velia.velia.core.ui.toLoadState
import com.velia.velia.notification.domain.model.NotificationFilter
import com.velia.velia.notification.domain.model.NotificationState
import com.velia.velia.notification.domain.stateflow.NotificationStateFlow
import com.velia.velia.notification.domain.usecase.FilterNotificationsUseCase
import com.velia.velia.notification.domain.usecase.GetNotificationsUseCase
import com.velia.velia.notification.domain.usecase.MarkAllNotificationsReadUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val getNotifications: GetNotificationsUseCase,
    private val markAllNotificationsRead: MarkAllNotificationsReadUseCase,
    private val filterNotifications: FilterNotificationsUseCase,
    notificationStateFlow: NotificationStateFlow,
    private val session: SessionStateFlow,
) : ViewModel() {

    private val _load = MutableStateFlow<LoadState<Unit>>(LoadState.Loading)
    val load: StateFlow<LoadState<Unit>> = _load.asStateFlow()

    val state: StateFlow<NotificationState> = notificationStateFlow.state

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    init {
        refresh()
    }

    fun refresh() {
        val userId = session.session.value?.userId ?: run {
            _load.value = LoadState.Error("Session expirée. Reconnectez-vous.")
            return
        }
        _load.value = LoadState.Loading
        viewModelScope.launch {
            _load.value = getNotifications(userId).toLoadState()
        }
    }

    fun selectFilter(filter: NotificationFilter) = filterNotifications(filter)

    fun markAllRead() {
        val userId = session.session.value?.userId ?: return
        viewModelScope.launch {
            markAllNotificationsRead(userId).onFailure {
                _messages.send(it.message ?: "Impossible de tout marquer comme lu")
            }
        }
    }

    fun secure() {
        _messages.trySend("Bientôt disponible")
    }
}
