package com.velia.velia.notification.domain.model

data class NotificationState(
    val notifications: List<Notification> = emptyList(),
    val filter: NotificationFilter = NotificationFilter.ALL,
) {
    val visible: List<Notification> get() = notifications.filter(filter::matches).sortedByDescending { it.date }
    val newNotifications: List<Notification> get() = visible.filter { !it.read }
    val earlierNotifications: List<Notification> get() = visible.filter { it.read }
    val unreadCount: Int get() = notifications.count { !it.read }
    val hasUnread: Boolean get() = unreadCount > 0
}
