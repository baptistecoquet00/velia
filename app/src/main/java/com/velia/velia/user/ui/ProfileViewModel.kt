package com.velia.velia.user.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.velia.velia.core.ui.LoadState
import com.velia.velia.user.domain.model.ProfilePreferences
import com.velia.velia.user.domain.model.User
import com.velia.velia.user.domain.stateflow.MutableProfileStateFlow
import com.velia.velia.user.domain.stateflow.ProfileStateFlow
import com.velia.velia.user.domain.stateflow.mutableProfileStateFlow
import com.velia.velia.user.domain.usecase.GetCurrentUserUseCase
import com.velia.velia.user.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: LoadState<User> = LoadState.Loading,
    val preferences: ProfilePreferences = ProfilePreferences(),
)

class ProfileViewModel(
    private val getCurrentUser: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val mutableProfile: MutableProfileStateFlow = mutableProfileStateFlow(),
) : ViewModel() {

    val profile: ProfileStateFlow = mutableProfile.asProfileStateFlow()

    private val error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileUiState> =
        combine(profile.user, profile.preferences, error) { user, preferences, error ->
            ProfileUiState(
                user = when {
                    user != null -> LoadState.Success(user)
                    error != null -> LoadState.Error(error)
                    else -> LoadState.Loading
                },
                preferences = preferences,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    init {
        load()
    }

    fun load() {
        error.value = null
        viewModelScope.launch {
            getCurrentUser().fold(
                onSuccess = { mutableProfile.set(it) },
                onFailure = { error.value = it.message ?: "Une erreur est survenue" },
            )
        }
    }

    fun onNotificationsChange(enabled: Boolean) {
        mutableProfile.setNotifications(enabled)
    }

    fun onFaceIdChange(enabled: Boolean) {
        mutableProfile.setFaceId(enabled)
    }

    fun logout() {
        mutableProfile.clear()
        logoutUseCase()
    }
}
