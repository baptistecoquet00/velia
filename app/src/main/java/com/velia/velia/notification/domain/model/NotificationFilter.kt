package com.velia.velia.notification.domain.model

enum class NotificationFilter {
    ALL,
    OPERATIONS,
    SECURITY;

    fun matches(notification: Notification): Boolean = when (this) {
        ALL -> true
        OPERATIONS -> notification.type == NotificationType.OPERATION
        SECURITY -> notification.type == NotificationType.SECURITY
    }
}
