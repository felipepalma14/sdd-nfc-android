package com.felipepalma14.tap2transfer.data.repository

import com.felipepalma14.tap2transfer.domain.model.ConfirmationState
import com.felipepalma14.tap2transfer.domain.repository.ConfirmationStateHolder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConfirmationStateHolderImpl @Inject constructor() : ConfirmationStateHolder {
    
    private val _state = MutableStateFlow<ConfirmationState>(ConfirmationState.Pending)
    override val state: StateFlow<ConfirmationState> = _state.asStateFlow()
    
    override val currentState: ConfirmationState
        get() = _state.value
    
    override fun waiting(sessionId: String, amount: Double) {
        _state.value = ConfirmationState.Waiting(sessionId, amount)
    }
    
    override fun confirm(agency: String, account: String, holderName: String) {
        val currentState = _state.value
        if (currentState is ConfirmationState.Waiting) {
            _state.value = ConfirmationState.Confirmed(
                sessionId = currentState.sessionId,
                amount = currentState.amount,
                agency = agency,
                account = account,
                holderName = holderName
            )
        }
    }
    
    override fun cancel() {
        _state.value = ConfirmationState.Cancelled
    }
    
    override fun cleanup() {
        _state.value = ConfirmationState.Done
    }
}
