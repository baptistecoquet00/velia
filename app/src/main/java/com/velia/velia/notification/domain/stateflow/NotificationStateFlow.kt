package com.velia.velia.notification.domain.stateflow

import com.velia.velia.notification.domain.model.Notification
import com.velia.velia.notification.domain.model.NotificationFilter
import com.velia.velia.notification.domain.model.NotificationState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface NotificationStateFlow {
    val state: StateFlow<NotificationState>
}

interface MutableNotificationStateFlow : NotificationStateFlow {
    fun set(notifications: List<Notification>)
    fun selectFilter(filter: NotificationFilter)
    fun markAllRead(): List<Notification>?
    fun restore(notifications: List<Notification>)
    fun asNotificationStateFlow(): NotificationStateFlow = ReadOnlyNotificationStateFlow(this)
}

private class ReadOnlyNotificationStateFlow(d: NotificationStateFlow) : NotificationStateFlow by d

private class NotificationStateFlowImpl(initial: NotificationState) : MutableNotificationStateFlow {
    private val _state = MutableStateFlow(initial)
    override val state = _state.asStateFlow()

    override fun set(notifications: List<Notification>) = _state.update { it.copy(notifications = notifications) }

    override fun selectFilter(filter: NotificationFilter) = _state.update { it.copy(filter = filter) }

    override fun markAllRead(): List<Notification>? {
        val previous = _state.value.notifications
        if (previous.none { !it.read }) return null
        _state.update { current -> current.copy(notifications = current.notifications.map { it.copy(read = true) }) }
        return previous
    }

    override fun restore(notifications: List<Notification>) = set(notifications)
}

fun mutableNotificationStateFlow(initial: NotificationState = NotificationState()): MutableNotificationStateFlow =
    NotificationStateFlowImpl(initial)
