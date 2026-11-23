package com.velia.velia.account.domain.usecase

import com.velia.velia.account.domain.model.Account
import com.velia.velia.account.domain.model.AccountType

class GetMainAccountUseCase {
    operator fun invoke(accounts: List<Account>): Account? = accounts.firstOrNull { it.type == AccountType.CHECKING }
}
