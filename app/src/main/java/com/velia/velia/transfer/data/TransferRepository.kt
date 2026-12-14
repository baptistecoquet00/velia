package com.velia.velia.transfer.data

import com.velia.velia.transfer.domain.model.Beneficiary
import com.velia.velia.transfer.domain.model.NewTransfer
import com.velia.velia.transfer.domain.model.Transfer

interface TransferRepository {
    suspend fun getBeneficiaries(userId: Int): Result<List<Beneficiary>>
    suspend fun send(transfer: NewTransfer): Result<Transfer>
    suspend fun getTransfer(id: Int): Result<Transfer>
}
