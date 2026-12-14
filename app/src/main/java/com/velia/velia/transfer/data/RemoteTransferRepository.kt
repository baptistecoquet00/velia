package com.velia.velia.transfer.data

import com.velia.velia.core.network.safeApiCall
import com.velia.velia.transfer.domain.model.Beneficiary
import com.velia.velia.transfer.domain.model.NewTransfer
import com.velia.velia.transfer.domain.model.Transfer

class RemoteTransferRepository(private val api: TransferApi) : TransferRepository {
    override suspend fun getBeneficiaries(userId: Int): Result<List<Beneficiary>> =
        safeApiCall { api.getBeneficiaries(userId).map { it.toDomain() } }

    override suspend fun send(transfer: NewTransfer): Result<Transfer> =
        safeApiCall { api.sendTransfer(transfer.toBody()).toDomain() }

    override suspend fun getTransfer(id: Int): Result<Transfer> =
        safeApiCall { api.getTransfer(id).toDomain() }
}
