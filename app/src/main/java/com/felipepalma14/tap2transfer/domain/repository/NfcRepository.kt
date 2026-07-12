package com.felipepalma14.tap2transfer.domain.repository

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import kotlinx.coroutines.flow.Flow

interface NfcRepository {
    fun startTransfer(amount: Double): Flow<CommandResult>
}
