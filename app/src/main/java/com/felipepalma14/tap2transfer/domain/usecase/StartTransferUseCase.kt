package com.felipepalma14.tap2transfer.domain.usecase

import android.util.Log
import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import com.felipepalma14.tap2transfer.domain.repository.NfcRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StartTransferUseCase @Inject constructor(
    private val nfcRepository: NfcRepository
) {

    companion object {
        private const val TAG = "StartTransferUseCase"
    }

    operator fun invoke(amount: Double): Flow<CommandResult> {
        Log.d(TAG, "Invoked with amount=$amount")
        return nfcRepository.startTransfer(amount)
    }
}
