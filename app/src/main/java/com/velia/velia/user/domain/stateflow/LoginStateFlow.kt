package com.velia.velia.user.domain.stateflow

import com.velia.velia.user.domain.model.LoginForm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface LoginStateFlow {
    val form: StateFlow<LoginForm>
}

interface MutableLoginStateFlow : LoginStateFlow {
    fun updateClientId(clientId: String)
    fun updateSecretCode(secretCode: String)
    fun setRememberMe(rememberMe: Boolean)
    fun clearSecretCode()
    fun clear()
    fun asLoginStateFlow(): LoginStateFlow = ReadOnlyLoginStateFlow(this)
}

private class ReadOnlyLoginStateFlow(d: LoginStateFlow) : LoginStateFlow by d

private class LoginStateFlowImpl(initial: LoginForm) : MutableLoginStateFlow {
    private val _form = MutableStateFlow(initial)
    override val form = _form.asStateFlow()

    override fun updateClientId(clientId: String) {
        _form.update { it.copy(clientId = clientId.digitsOnly(LoginForm.CLIENT_ID_LENGTH)) }
    }

    override fun updateSecretCode(secretCode: String) {
        _form.update { it.copy(secretCode = secretCode.digitsOnly(LoginForm.SECRET_CODE_LENGTH)) }
    }

    override fun setRememberMe(rememberMe: Boolean) {
        _form.update { it.copy(rememberMe = rememberMe) }
    }

    override fun clearSecretCode() {
        _form.update { it.copy(secretCode = "") }
    }

    override fun clear() {
        _form.value = LoginForm()
    }
}

private fun String.digitsOnly(max: Int): String = filter { it in '0'..'9' }.take(max)

fun mutableLoginStateFlow(initial: LoginForm = LoginForm()): MutableLoginStateFlow = LoginStateFlowImpl(initial)
