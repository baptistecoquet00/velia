package com.velia.velia.account.domain.usecase

import com.velia.velia.account.domain.stateflow.MutableHomeStateFlow
import com.velia.velia.core.session.SessionStateFlow

class LoadHomeUseCase(
    private val session: SessionStateFlow,
    private val home: MutableHomeStateFlow,
    private val getAccounts: GetAccountsUseCase,
    private val getMainAccount: GetMainAccountUseCase,
    private val getRecentOperations: GetRecentOperationsUseCase,
) {
    suspend operator fun invoke() {
        val current = session.session.value
        home.startLoading(current)
        if (current == null) {
            home.fail(NO_SESSION)
            return
        }
        val accounts = getAccounts(current.userId).getOrElse {
            home.fail(it.message ?: GENERIC_ERROR)
            return
        }
        val mainAccount = getMainAccount(accounts)
        val operations = if (mainAccount == null) {
            emptyList()
        } else {
            getRecentOperations(mainAccount.id).getOrElse {
                home.fail(it.message ?: GENERIC_ERROR)
                return
            }
        }
        home.set(accounts, mainAccount, operations)
    }

    companion object {
        const val NO_SESSION = "Session expirée. Veuillez vous reconnecter."
        const val GENERIC_ERROR = "Une erreur est survenue"
    }
}
