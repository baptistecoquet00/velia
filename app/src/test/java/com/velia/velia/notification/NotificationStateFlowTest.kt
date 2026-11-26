package com.velia.velia.notification

import com.velia.velia.notification.domain.model.NotificationFilter
import com.velia.velia.notification.domain.stateflow.mutableNotificationStateFlow
import com.velia.velia.notification.domain.usecase.FilterNotificationsUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationStateFlowTest {

    private val stateFlow = mutableNotificationStateFlow().apply { set(sampleNotifications) }
    private val filter = FilterNotificationsUseCase(stateFlow)

    private val state get() = stateFlow.state.value

    @Test
    fun `all filter shows every notification sorted by date`() {
        assertEquals(listOf(1, 2, 3, 5, 4), state.visible.map { it.id })
    }

    @Test
    fun `operations filter keeps only operation notifications`() {
        filter(NotificationFilter.OPERATIONS)

        assertEquals(NotificationFilter.OPERATIONS, state.filter)
        assertEquals(listOf(1, 2, 4), state.visible.map { it.id })
    }

    @Test
    fun `security filter keeps only security notifications`() {
        filter(NotificationFilter.SECURITY)

        assertEquals(listOf(3, 5), state.visible.map { it.id })
    }

    @Test
    fun `sections split unread and read notifications`() {
        assertEquals(listOf(1, 2, 5), state.newNotifications.map { it.id })
        assertEquals(listOf(3, 4), state.earlierNotifications.map { it.id })
    }

    @Test
    fun `sections follow the selected filter`() {
        filter(NotificationFilter.SECURITY)

        assertEquals(listOf(5), state.newNotifications.map { it.id })
        assertEquals(listOf(3), state.earlierNotifications.map { it.id })
    }

    @Test
    fun `unread count ignores the filter`() {
        assertEquals(3, state.unreadCount)
        filter(NotificationFilter.OPERATIONS)
        assertEquals(3, state.unreadCount)
        assertTrue(state.hasUnread)
    }

    @Test
    fun `mark all read marks everything and returns the previous list`() {
        val previous = stateFlow.markAllRead()

        assertEquals(sampleNotifications, previous)
        assertEquals(0, state.unreadCount)
        assertFalse(state.hasUnread)
        assertTrue(state.newNotifications.isEmpty())
        assertEquals(5, state.earlierNotifications.size)
    }

    @Test
    fun `mark all read does nothing when everything is already read`() {
        stateFlow.markAllRead()

        assertNull(stateFlow.markAllRead())
    }

    @Test
    fun `restore puts back the previous notifications`() {
        val previous = checkNotNull(stateFlow.markAllRead())

        stateFlow.restore(previous)

        assertEquals(3, state.unreadCount)
    }
}
