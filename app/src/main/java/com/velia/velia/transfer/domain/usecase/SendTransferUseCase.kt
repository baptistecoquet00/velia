package com.velia.velia.transfer.domain.usecase

import com.velia.velia.transfer.data.TransferRepository
import com.velia.velia.transfer.domain.model.NewTransfer
import com.velia.velia.transfer.domain.model.SecretCode
import com.velia.velia.transfer.domain.model.Transfer
import com.velia.velia.transfer.domain.model.TransferException
import com.velia.velia.transfer.domain.model.TransferForm

class SendTransferUseCase(private val repository: TransferRepository) {
    suspend operator fun invoke(form: TransferForm, secretCode: String): Result<Transfer> {
        if (!SecretCode.isValid(secretCode)) return Result.failure(TransferException.InvalidSecretCode())
        val account = form.account
        val beneficiary = form.beneficiary
        val amount = form.amount
        if (!form.canSubmit || account == null || beneficiary == null || amount == null) {
            return Result.failure(TransferException.InvalidForm(form.error ?: "Formulaire incomplet"))
        }
        return repository.send(
            NewTransfer(
                fromAccountId = account.id,
                toUserId = beneficiary.userId,
                amount = amount,
                reason = form.reason.trim(),
                type = form.type,
            ),
        )
    }
}
