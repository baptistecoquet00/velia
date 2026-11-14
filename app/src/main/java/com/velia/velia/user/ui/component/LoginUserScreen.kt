package com.velia.velia.user.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.velia.velia.user.ui.UserViewModel
import com.velia.velia.user.ui.state.collectAsLoginUserState
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginUserScreen(
    viewModel: UserViewModel = viewModel()
) {
    val login by viewModel.loginState.collectAsLoginUserState()

    LoginUserContent(
        login = login,
        onIdClientChange = viewModel::onIdClientChange,
        onSecretCodeChange = viewModel::onSecretCodeChange
    )
}
