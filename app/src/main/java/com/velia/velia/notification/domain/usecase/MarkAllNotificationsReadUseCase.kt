package com.velia.velia.notification.domain.usecase

import com.velia.velia.notification.data.NotificationRepository
import com.velia.velia.notification.domain.stateflow.MutableNotificationStateFlow

class MarkAllNotificationsReadUseCase(
    private val repository: NotificationRepository,
    private val stateFlow: MutableNotificationStateFlow,
) {
    suspend operator fun invoke(userId: Int): Result<Unit> {
        val previous = stateFlow.markAllRead() ?: return Result.success(Unit)
        return repository.markAllRead(userId).onFailure { stateFlow.restore(previous) }
    }
}
