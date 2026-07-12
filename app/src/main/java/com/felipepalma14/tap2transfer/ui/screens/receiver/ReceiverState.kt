package com.felipepalma14.tap2transfer.ui.screens.receiver

sealed class ReceiverState {
    data object Idle : ReceiverState()
    data object Waiting : ReceiverState()
    data class Error(val message: String) : ReceiverState()
}
