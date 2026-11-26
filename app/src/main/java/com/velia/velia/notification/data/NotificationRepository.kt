package com.velia.velia.notification.data

import com.velia.velia.notification.domain.model.Notification

interface NotificationRepository {
    suspend fun getNotifications(userId: Int): Result<List<Notification>>
    suspend fun markAllRead(userId: Int): Result<Unit>
}
