package com.velia.velia.notification.data

import com.velia.velia.core.format.toLocalDateTime
import com.velia.velia.notification.domain.model.Notification
import com.velia.velia.notification.domain.model.NotificationType

data class NotificationDto(
    val id: Int,
    val fromAccountId: Int?,
    val date: String,
    val type: String,
    val title: String,
    val message: String,
    val read: Boolean,
)

fun NotificationDto.toDomain() = Notification(
    id = id,
    fromAccountId = fromAccountId,
    date = date.toLocalDateTime(),
    type = NotificationType.valueOf(type),
    title = title,
    message = message,
    read = read,
)
