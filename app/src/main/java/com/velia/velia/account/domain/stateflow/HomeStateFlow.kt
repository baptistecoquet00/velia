package com.velia.velia.account.domain.stateflow

import com.velia.velia.account.domain.model.Account
import com.velia.velia.account.domain.model.Home
import com.velia.velia.core.session.Session
import com.velia.velia.operation.domain.model.Operation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface HomeStateFlow {
    val home: StateFlow<Home>
}

interface MutableHomeStateFlow : HomeStateFlow {
    fun startLoading(session: Session?)
    fun set(accounts: List<Account>, mainAccount: Account?, recentOperations: List<Operation>)
    fun fail(message: String)
    fun asHomeStateFlow(): HomeStateFlow = ReadOnlyHomeStateFlow(this)
}

private class ReadOnlyHomeStateFlow(d: HomeStateFlow) : HomeStateFlow by d

private class HomeStateFlowImpl(initial: Home) : MutableHomeStateFlow {
    private val _home = MutableStateFlow(initial)
    override val home = _home.asStateFlow()

    override fun startLoading(session: Session?) =
        _home.update { it.copy(session = session, loading = true, error = null) }

    override fun set(accounts: List<Account>, mainAccount: Account?, recentOperations: List<Operation>) =
        _home.update {
            it.copy(
                accounts = accounts,
                mainAccount = mainAccount,
                recentOperations = recentOperations,
                loading = false,
                error = null,
            )
        }

    override fun fail(message: String) = _home.update { it.copy(loading = false, error = message) }
}

fun mutableHomeStateFlow(initial: Home = Home()): MutableHomeStateFlow = HomeStateFlowImpl(initial)
