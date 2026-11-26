package com.velia.velia.notification.domain.usecase

import com.velia.velia.notification.domain.model.NotificationFilter
import com.velia.velia.notification.domain.stateflow.MutableNotificationStateFlow

class FilterNotificationsUseCase(private val stateFlow: MutableNotificationStateFlow) {
    operator fun invoke(filter: NotificationFilter) = stateFlow.selectFilter(filter)
}
