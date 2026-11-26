package com.velia.velia.notification.domain.usecase

import com.velia.velia.notification.data.NotificationRepository
import com.velia.velia.notification.domain.stateflow.MutableNotificationStateFlow

class GetNotificationsUseCase(
    private val repository: NotificationRepository,
    private val stateFlow: MutableNotificationStateFlow,
) {
    suspend operator fun invoke(userId: Int): Result<Unit> =
        repository.getNotifications(userId).map { stateFlow.set(it) }
}
