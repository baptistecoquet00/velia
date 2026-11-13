package com.velia.velia.user.ui.stateflow

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velia.velia.user.domain.LoginUserStateFlow
import com.velia.velia.user.ui.LoginUser


@Composable
fun LoginUserStateFlow.collectAsLoginUserState(): State<LoginUser> =
    login.collectAsStateWithLifecycle()