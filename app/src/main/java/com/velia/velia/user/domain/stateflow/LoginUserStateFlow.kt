package com.velia.velia.user.domain

import com.velia.velia.user.ui.LoginUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface LoginUserStateFlow {
    val login: StateFlow<LoginUser>
}

interface MutableLoginUserStateFlow : LoginUserStateFlow {
    fun updateIdClient(idClient: String)
    fun updateSecretCode(secretCode: String)
    fun clear()
    fun asLoginUserStateFlow(): LoginUserStateFlow = ReadOnlyLoginUserStateFlow(this)
}

private class ReadOnlyLoginUserStateFlow(d: LoginUserStateFlow) : LoginUserStateFlow by d

private class LoginUserStateFlowImpl(initial: LoginUser) : MutableLoginUserStateFlow {
    private val _login = MutableStateFlow(initial)
    override val login = _login.asStateFlow()

    override fun updateIdClient(idClient: String) = _login.update { it.copy(idClient = idClient) }
    override fun updateSecretCode(secretCode: String) = _login.update { it.copy(secretCode = secretCode) }
    override fun clear() { _login.value = LoginUser() }
}

fun mutableLoginUserStateFlow(initial: LoginUser = LoginUser()): MutableLoginUserStateFlow =
    LoginUserStateFlowImpl(initial)
