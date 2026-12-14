package com.velia.velia.transfer.domain.usecase

import com.velia.velia.transfer.data.TransferRepository
import com.velia.velia.transfer.domain.model.Transfer

class GetTransferUseCase(private val repository: TransferRepository) {
    suspend operator fun invoke(id: Int): Result<Transfer> = repository.getTransfer(id)
}
