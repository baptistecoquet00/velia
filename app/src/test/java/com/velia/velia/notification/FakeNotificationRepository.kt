package com.velia.velia.notification

import com.velia.velia.notification.data.NotificationRepository
import com.velia.velia.notification.domain.model.Notification
import com.velia.velia.notification.domain.model.NotificationType
import kotlinx.coroutines.CompletableDeferred
import java.time.LocalDateTime

class FakeNotificationRepository(
    var notifications: Result<List<Notification>> = Result.success(sampleNotifications),
    var markAllReadResult: Result<Unit> = Result.success(Unit),
) : NotificationRepository {
    var markAllReadGate: CompletableDeferred<Unit>? = null
    var markAllReadCalls = 0
        private set

    override suspend fun getNotifications(userId: Int): Result<List<Notification>> = notifications

    override suspend fun markAllRead(userId: Int): Result<Unit> {
        markAllReadCalls++
        markAllReadGate?.await()
        return markAllReadResult
    }
}

val sampleNotifications = listOf(
    notification(1, NotificationType.OPERATION, read = false, LocalDateTime.of(2026, 10, 29, 14, 5)),
    notification(2, NotificationType.OPERATION, read = false, LocalDateTime.of(2026, 10, 29, 11, 20)),
    notification(3, NotificationType.SECURITY, read = true, LocalDateTime.of(2026, 10, 28, 21, 47)),
    notification(4, NotificationType.OPERATION, read = true, LocalDateTime.of(2026, 10, 1, 8, 0)),
    notification(5, NotificationType.SECURITY, read = false, LocalDateTime.of(2026, 10, 27, 9, 0)),
)

fun notification(id: Int, type: NotificationType, read: Boolean, date: LocalDateTime) =
    Notification(id, null, date, type, "Title $id", "Message $id", read)
