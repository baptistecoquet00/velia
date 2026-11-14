package com.velia.velia.user.domain.stateflow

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

private const val ID_CLIENT_LENGTH = 8
private const val SECRET_CODE_LENGTH = 6
private class LoginUserStateFlowImpl(initial: LoginUser) : MutableLoginUserStateFlow {
    private val _login = MutableStateFlow(initial)
    override val login = _login.asStateFlow()

    override fun updateIdClient(idClient: String) = if(idClient.length == ID_CLIENT_LENGTH && idClient.all{  it.digitToIntOrNull() != null }) _login.update { it.copy(idClient = idClient)  }  else {}
    override fun updateSecretCode(secretCode: String) = if (secretCode.length == SECRET_CODE_LENGTH && secretCode.all { it.digitToIntOrNull() != null }) _login.update { it.copy(secretCode = secretCode) } else {}
    override fun clear() { _login.value = LoginUser() }
}




    fun mutableLoginUserStateFlow(initial: LoginUser = LoginUser()): MutableLoginUserStateFlow =
    LoginUserStateFlowImpl(initial)
