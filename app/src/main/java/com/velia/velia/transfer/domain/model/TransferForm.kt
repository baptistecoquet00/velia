package com.velia.velia.transfer.domain.model

import com.velia.velia.account.domain.model.Account
import java.math.BigDecimal
import java.math.RoundingMode

data class TransferForm(
    val account: Account? = null,
    val beneficiaries: List<Beneficiary> = emptyList(),
    val beneficiary: Beneficiary? = null,
    val amountInput: String = "",
    val reason: String = "",
    val instant: Boolean = true,
) {
    val amount: BigDecimal? get() = amountInput.toAmount()

    val spendableLimit: BigDecimal? get() = account?.let { it.balance + (it.overdraftLimit ?: BigDecimal.ZERO) }

    val type: TransferType get() = if (instant) TransferType.INSTANT else TransferType.STANDARD

    val error: String?
        get() {
            val amount = amount ?: return null
            val limit = spendableLimit
            return when {
                amount.signum() <= 0 -> ERROR_ZERO_AMOUNT
                limit != null && amount > limit -> ERROR_INSUFFICIENT_FUNDS
                beneficiary == null -> ERROR_MISSING_BENEFICIARY
                else -> null
            }
        }

    val canSubmit: Boolean
        get() = account != null && beneficiary != null && (amount?.signum() ?: 0) > 0 && error == null

    companion object {
        const val REASON_MAX_LENGTH = 140
        const val ERROR_ZERO_AMOUNT = "Le montant doit être supérieur à 0 €"
        const val ERROR_INSUFFICIENT_FUNDS = "Montant supérieur au solde disponible, découvert compris"
        const val ERROR_MISSING_BENEFICIARY = "Choisissez un bénéficiaire"
        private val AMOUNT_PATTERN = Regex("^\\d{0,9}(,\\d{0,2})?$")

        fun isValidAmountInput(text: String): Boolean = AMOUNT_PATTERN.matches(text)

        fun String.toAmount(): BigDecimal? {
            if (none { it.isDigit() } || !isValidAmountInput(this)) return null
            val normalized = replace(',', '.').let { if (it.startsWith(".")) "0$it" else it }.removeSuffix(".")
            return normalized.toBigDecimalOrNull()?.setScale(2, RoundingMode.UNNECESSARY)
        }
    }
}
