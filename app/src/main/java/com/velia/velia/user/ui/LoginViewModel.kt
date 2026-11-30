package com.velia.velia.user.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.velia.velia.core.network.ApiException
import com.velia.velia.user.domain.model.LoginForm
import com.velia.velia.user.domain.stateflow.LoginStateFlow
import com.velia.velia.user.domain.stateflow.MutableLoginStateFlow
import com.velia.velia.user.domain.stateflow.mutableLoginStateFlow
import com.velia.velia.user.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val form: LoginForm = LoginForm(),
    val submitting: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
)

private data class LoginStatus(
    val submitting: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
)

class LoginViewModel(
    private val login: LoginUseCase,
    private val loginForm: MutableLoginStateFlow = mutableLoginStateFlow(),
) : ViewModel() {

    val form: LoginStateFlow = loginForm.asLoginStateFlow()

    private val status = MutableStateFlow(LoginStatus())

    val uiState: StateFlow<LoginUiState> = combine(form.form, status) { form, status ->
        LoginUiState(form = form, submitting = status.submitting, error = status.error, loggedIn = status.loggedIn)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LoginUiState(form = form.form.value))

    fun onClientIdChange(value: String) {
        loginForm.updateClientId(value)
        status.update { it.copy(error = null) }
    }

    fun onSecretCodeChange(value: String) {
        loginForm.updateSecretCode(value)
        status.update { it.copy(error = null) }
    }

    fun onRememberMeChange(value: Boolean) {
        loginForm.setRememberMe(value)
    }

    fun submit() {
        val current = form.form.value
        if (!current.canSubmit || status.value.submitting) return
        status.value = LoginStatus(submitting = true)
        viewModelScope.launch {
            login(current.clientId, current.secretCode).fold(
                onSuccess = { status.value = LoginStatus(loggedIn = true) },
                onFailure = { error ->
                    loginForm.clearSecretCode()
                    status.value = LoginStatus(error = error.toLoginMessage())
                },
            )
        }
    }

    fun onLoggedInHandled() {
        loginForm.clearSecretCode()
        status.value = LoginStatus()
    }

    private fun Throwable.toLoginMessage(): String = when {
        this is ApiException && code == 401 -> "Identifiant client ou code secret incorrect."
        else -> message ?: "Une erreur est survenue"
    }
}
