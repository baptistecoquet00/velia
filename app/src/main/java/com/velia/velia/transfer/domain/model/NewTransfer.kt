package com.velia.velia.transfer.domain.model

import java.math.BigDecimal

data class NewTransfer(
    val fromAccountId: Int,
    val toUserId: Int,
    val amount: BigDecimal,
    val reason: String,
    val type: TransferType,
)
