package com.velia.velia.user.ui

import androidx.lifecycle.ViewModel
import com.velia.velia.user.domain.stateflow.LoginUserStateFlow
import com.velia.velia.user.domain.stateflow.mutableLoginUserStateFlow

class UserViewModel : ViewModel() {
    private val _loginState = mutableLoginUserStateFlow()
    val loginState: LoginUserStateFlow = _loginState.asLoginUserStateFlow()

    fun onIdClientChange(value: String) = _loginState.updateIdClient(value)
    fun onSecretCodeChange(value: String) = _loginState.updateSecretCode(value)
}