package com.velia.velia.notification.data

import com.velia.velia.core.network.safeApiCall
import com.velia.velia.notification.domain.model.Notification

class RemoteNotificationRepository(private val api: NotificationApi) : NotificationRepository {
    override suspend fun getNotifications(userId: Int): Result<List<Notification>> =
        safeApiCall { api.getNotifications(userId).map { it.toDomain() } }

    override suspend fun markAllRead(userId: Int): Result<Unit> =
        safeApiCall { api.markAllRead(userId) }
}
