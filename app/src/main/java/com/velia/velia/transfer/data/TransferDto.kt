package com.velia.velia.transfer.data

import com.velia.velia.core.format.toLocalDateTime
import com.velia.velia.transfer.domain.model.Beneficiary
import com.velia.velia.transfer.domain.model.NewTransfer
import com.velia.velia.transfer.domain.model.Transfer
import com.velia.velia.transfer.domain.model.TransferType
import java.math.BigDecimal

data class BeneficiaryDto(
    val userId: Int,
    val lastName: String,
    val firstName: String,
    val iban: String,
)

data class TransferDto(
    val id: Int,
    val fromAccountId: Int,
    val toUserId: Int,
    val beneficiaryName: String,
    val iban: String,
    val amount: BigDecimal,
    val reason: String?,
    val type: String,
    val date: String,
)

data class NewTransferBody(
    val fromAccountId: Int,
    val toUserId: Int,
    val amount: BigDecimal,
    val reason: String,
    val type: String,
)

fun BeneficiaryDto.toDomain() = Beneficiary(userId = userId, lastName = lastName, firstName = firstName, iban = iban)

fun TransferDto.toDomain() = Transfer(
    id = id,
    fromAccountId = fromAccountId,
    toUserId = toUserId,
    beneficiaryName = beneficiaryName,
    iban = iban,
    amount = amount,
    reason = reason.orEmpty(),
    type = TransferType.entries.firstOrNull { it.name == type } ?: TransferType.STANDARD,
    date = date.toLocalDateTime(),
)

fun NewTransfer.toBody() = NewTransferBody(
    fromAccountId = fromAccountId,
    toUserId = toUserId,
    amount = amount,
    reason = reason,
    type = type.name,
)
