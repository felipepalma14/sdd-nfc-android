package com.felipepalma14.tap2transfer.ui.screens.sender

import com.felipepalma14.tap2transfer.domain.model.AccountData

sealed class NfcState {
    data object Idle : NfcState()
    data object Connecting : NfcState()
    data object WaitingConfirmation : NfcState()
    data class Success(val data: AccountData) : NfcState()
    data class Error(val message: String) : NfcState()
}
