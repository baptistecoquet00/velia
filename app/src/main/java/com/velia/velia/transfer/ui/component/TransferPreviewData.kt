package com.velia.velia.transfer.ui.component

import androidx.compose.ui.graphics.Color
import com.velia.velia.account.domain.model.Account
import com.velia.velia.account.domain.model.AccountType
import com.velia.velia.transfer.domain.model.Beneficiary
import com.velia.velia.transfer.domain.model.Transfer
import com.velia.velia.transfer.domain.model.TransferForm
import com.velia.velia.transfer.domain.model.TransferType
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

internal val SelectedRingColor = Color(0xFFD9B8E8)
internal val OnHeaderSoftColor = Color(0xFFF7EEFB)
internal val CardShadowColor = Color(0x1F3C1450)

internal object TransferPreviewData {
    val account = Account(
        id = 1,
        ownerId = 1,
        label = "Compte courant",
        iban = "FR76 3000 6000 0112 3456 7890 189",
        balance = BigDecimal("12480.35"),
        openDate = LocalDate.of(2019, 3, 12),
        type = AccountType.CHECKING,
        overdraftLimit = BigDecimal("500.00"),
    )

    val beneficiaries = listOf(
        Beneficiary(2, "Bernard", "Lucas", "FR76 1027 8060 3100 0205 9034"),
        Beneficiary(3, "Dubois", "Sarah", "FR76 3000 4000 0312 3456 7812"),
        Beneficiary(4, "Roux", "Thomas", "FR76 1820 6000 4512 3456 7801"),
        Beneficiary(5, "Moreau", "Inès", "FR76 1440 7000 0912 3456 7845"),
    )

    val form = TransferForm(
        account = account,
        beneficiaries = beneficiaries,
        beneficiary = beneficiaries.first(),
        amountInput = "150,00",
        reason = "Restaurant samedi",
        instant = true,
    )

    val transfer = Transfer(
        id = 42,
        fromAccountId = 1,
        toUserId = 2,
        beneficiaryName = "Lucas Bernard",
        iban = "FR76 1027 8060 3100 0205 9034",
        amount = BigDecimal("150.00"),
        reason = "Restaurant samedi",
        type = TransferType.INSTANT,
        date = LocalDateTime.of(2026, 10, 29, 14, 32),
    )
}
