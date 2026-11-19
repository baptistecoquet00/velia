package com.velia.velia.core.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Utilisateur connecté, partagé entre les features (seul l'id circule, chaque feature charge ses données). */
data class Session(val userId: Int, val prenom: String, val nom: String)

interface SessionStateFlow {
    val session: StateFlow<Session?>
    val requireUserId: Int get() = checkNotNull(session.value) { "Aucun utilisateur connecté" }.userId
}

interface MutableSessionStateFlow : SessionStateFlow {
    fun open(session: Session)
    fun close()
    fun asSessionStateFlow(): SessionStateFlow = ReadOnlySessionStateFlow(this)
}

private class ReadOnlySessionStateFlow(d: SessionStateFlow) : SessionStateFlow by d

private class SessionStateFlowImpl : MutableSessionStateFlow {
    private val _session = MutableStateFlow<Session?>(null)
    override val session = _session.asStateFlow()
    override fun open(session: Session) { _session.value = session }
    override fun close() { _session.value = null }
}

fun mutableSessionStateFlow(): MutableSessionStateFlow = SessionStateFlowImpl()
