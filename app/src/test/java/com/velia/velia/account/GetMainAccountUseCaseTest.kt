package com.velia.velia.account

import com.velia.velia.account.domain.model.AccountType
import com.velia.velia.account.domain.usecase.GetMainAccountUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GetMainAccountUseCaseTest {
    private val getMainAccount = GetMainAccountUseCase()

    @Test
    fun `returns the first checking account even when a savings account comes first`() {
        val accounts = listOf(
            account(1, AccountType.SAVINGS),
            account(2, AccountType.CHECKING),
            account(3, AccountType.CHECKING),
        )

        assertEquals(2, getMainAccount(accounts)?.id)
    }

    @Test
    fun `returns null when there is no checking account`() {
        assertNull(getMainAccount(listOf(account(1, AccountType.SAVINGS))))
        assertNull(getMainAccount(emptyList()))
    }
}
