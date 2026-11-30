package com.velia.velia.user.domain.stateflow

import com.velia.velia.user.domain.model.ProfilePreferences
import com.velia.velia.user.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface ProfileStateFlow {
    val user: StateFlow<User?>
    val preferences: StateFlow<ProfilePreferences>
}

interface MutableProfileStateFlow : ProfileStateFlow {
    fun set(user: User)
    fun setNotifications(enabled: Boolean)
    fun setFaceId(enabled: Boolean)
    fun clear()
    fun asProfileStateFlow(): ProfileStateFlow = ReadOnlyProfileStateFlow(this)
}

private class ReadOnlyProfileStateFlow(d: ProfileStateFlow) : ProfileStateFlow by d

private class ProfileStateFlowImpl(initial: ProfilePreferences) : MutableProfileStateFlow {
    private val _user = MutableStateFlow<User?>(null)
    private val _preferences = MutableStateFlow(initial)
    override val user = _user.asStateFlow()
    override val preferences = _preferences.asStateFlow()

    override fun set(user: User) {
        _user.value = user
    }

    override fun setNotifications(enabled: Boolean) {
        _preferences.update { it.copy(notifications = enabled) }
    }

    override fun setFaceId(enabled: Boolean) {
        _preferences.update { it.copy(faceId = enabled) }
    }

    override fun clear() {
        _user.value = null
    }
}

fun mutableProfileStateFlow(initial: ProfilePreferences = ProfilePreferences()): MutableProfileStateFlow =
    ProfileStateFlowImpl(initial)
