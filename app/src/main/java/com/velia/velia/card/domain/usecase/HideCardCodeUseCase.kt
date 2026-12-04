package com.velia.velia.card.domain.usecase

import com.velia.velia.card.domain.stateflow.MutableCardStateFlow

class HideCardCodeUseCase(private val state: MutableCardStateFlow) {
    operator fun invoke() = state.hideCode()
}
