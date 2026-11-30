package com.velia.velia.user.domain.model

data class LoginForm(
    val clientId: String = "",
    val secretCode: String = "",
    val rememberMe: Boolean = true,
) {
    val canSubmit: Boolean
        get() = clientId.length == CLIENT_ID_LENGTH && secretCode.length == SECRET_CODE_LENGTH

    companion object {
        const val CLIENT_ID_LENGTH = 10
        const val SECRET_CODE_LENGTH = 6
    }
}
