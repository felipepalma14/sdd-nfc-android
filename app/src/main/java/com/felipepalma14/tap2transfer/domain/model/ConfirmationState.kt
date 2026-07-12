package com.felipepalma14.tap2transfer.domain.model

sealed class ConfirmationState {
    data object Pending : ConfirmationState()
    data class Waiting(
        val sessionId: String,
        val amount: Double
    ) : ConfirmationState()
    data class Confirmed(
        val sessionId: String,
        val amount: Double,
        val agency: String,
        val account: String,
        val holderName: String
    ) : ConfirmationState()
    data object Cancelled : ConfirmationState()
    data object Done : ConfirmationState()
}
