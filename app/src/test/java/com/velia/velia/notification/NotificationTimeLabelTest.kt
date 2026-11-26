package com.velia.velia.notification

import com.velia.velia.notification.domain.model.NotificationType
import com.velia.velia.notification.ui.component.timeLabel
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class NotificationTimeLabelTest {

    private val today = LocalDate.of(2026, 10, 29)

    private fun labelFor(date: LocalDateTime) = notification(1, NotificationType.OPERATION, false, date).timeLabel(today)

    @Test
    fun `today shows the time`() {
        assertEquals("14:05", labelFor(LocalDateTime.of(2026, 10, 29, 14, 5)))
    }

    @Test
    fun `yesterday shows Hier`() {
        assertEquals("Hier", labelFor(LocalDateTime.of(2026, 10, 28, 21, 47)))
    }

    @Test
    fun `older dates show day and month`() {
        assertEquals("1 oct.", labelFor(LocalDateTime.of(2026, 10, 1, 8, 0)))
    }
}
