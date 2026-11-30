package com.velia.velia.user.domain.usecase

import com.velia.velia.core.session.MutableSessionStateFlow

class LogoutUseCase(private val session: MutableSessionStateFlow) {
    operator fun invoke() {
        session.close()
    }
}
