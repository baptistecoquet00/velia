package com.velia.velia.notification

import com.velia.velia.core.network.ApiException
import com.velia.velia.notification.domain.stateflow.mutableNotificationStateFlow
import com.velia.velia.notification.domain.usecase.GetNotificationsUseCase
import com.velia.velia.notification.domain.usecase.MarkAllNotificationsReadUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationUseCaseTest {

    private val repository = FakeNotificationRepository()
    private val stateFlow = mutableNotificationStateFlow()
    private val getNotifications = GetNotificationsUseCase(repository, stateFlow)
    private val markAllRead = MarkAllNotificationsReadUseCase(repository, stateFlow)

    private val state get() = stateFlow.state.value

    @Test
    fun `get notifications fills the state`() = runTest {
        val result = getNotifications(1)

        assertTrue(result.isSuccess)
        assertEquals(sampleNotifications, state.notifications)
    }

    @Test
    fun `get notifications failure keeps the state and returns the error`() = runTest {
        repository.notifications = Result.failure(ApiException(500, "Erreur serveur"))

        val result = getNotifications(1)

        assertEquals("Erreur serveur", result.exceptionOrNull()?.message)
        assertTrue(state.notifications.isEmpty())
    }

    @Test
    fun `mark all read is optimistic`() = runTest {
        getNotifications(1)
        val gate = CompletableDeferred<Unit>()
        repository.markAllReadGate = gate

        val call = async { markAllRead(1) }
        runCurrent()

        assertEquals(0, state.unreadCount)
        gate.complete(Unit)
        assertTrue(call.await().isSuccess)
        assertEquals(0, state.unreadCount)
    }

    @Test
    fun `mark all read rolls back on failure`() = runTest {
        getNotifications(1)
        val gate = CompletableDeferred<Unit>()
        repository.markAllReadGate = gate
        repository.markAllReadResult = Result.failure(ApiException(null, "Serveur injoignable"))

        val call = async { markAllRead(1) }
        runCurrent()
        assertEquals(0, state.unreadCount)

        gate.complete(Unit)
        val result = call.await()

        assertEquals("Serveur injoignable", result.exceptionOrNull()?.message)
        assertEquals(3, state.unreadCount)
        assertEquals(sampleNotifications, state.notifications)
    }

    @Test
    fun `mark all read skips the server when nothing is unread`() = runTest {
        stateFlow.set(sampleNotifications.map { it.copy(read = true) })

        val result = markAllRead(1)

        assertTrue(result.isSuccess)
        assertEquals(0, repository.markAllReadCalls)
    }
}
