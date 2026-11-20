package com.velia.velia.notification.domain.model

import java.time.LocalDateTime

enum class NotificationType { SECURITY, OPERATION }

data class Notification(
    val id: Int,
    val fromAccountId: Int?,
    val date: LocalDateTime,
    val type: NotificationType,
    val title: String,
    val message: String,
    val read: Boolean,
)
