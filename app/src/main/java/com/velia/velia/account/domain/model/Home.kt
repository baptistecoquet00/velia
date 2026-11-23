package com.velia.velia.account.domain.model

import com.velia.velia.core.session.Session
import com.velia.velia.operation.domain.model.Operation

data class Home(
    val session: Session? = null,
    val accounts: List<Account> = emptyList(),
    val mainAccount: Account? = null,
    val recentOperations: List<Operation> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
) {
    val otherAccounts: List<Account> get() = accounts.filter { it.id != mainAccount?.id }
}
