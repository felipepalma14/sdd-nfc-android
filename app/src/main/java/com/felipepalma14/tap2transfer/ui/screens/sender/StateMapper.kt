package com.felipepalma14.tap2transfer.ui.screens.sender

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import javax.inject.Inject

class StateMapper @Inject constructor() {

    fun mapToNfcState(result: CommandResult): NfcState {
        return when (result) {
            is CommandResult.SelectSent -> NfcState.Connecting
            is CommandResult.SessionInitialized -> NfcState.Connecting
            is CommandResult.WaitingConfirmation -> NfcState.WaitingConfirmation
            is CommandResult.AccountReceived -> NfcState.Success(result.data)
            is CommandResult.Error -> NfcState.Error(result.message)
        }
    }
}
