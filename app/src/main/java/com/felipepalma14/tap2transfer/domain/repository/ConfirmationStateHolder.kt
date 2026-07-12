package com.felipepalma14.tap2transfer.domain.repository

import com.felipepalma14.tap2transfer.domain.model.ConfirmationState
import kotlinx.coroutines.flow.StateFlow

interface ConfirmationStateHolder {
    val state: StateFlow<ConfirmationState>
    val currentState: ConfirmationState
    
    fun waiting(sessionId: String, amount: Double)
    fun confirm(agency: String, account: String, holderName: String)
    fun cancel()
    fun cleanup()
}
