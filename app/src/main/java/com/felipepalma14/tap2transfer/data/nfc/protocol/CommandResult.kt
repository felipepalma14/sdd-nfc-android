package com.felipepalma14.tap2transfer.data.nfc.protocol

import com.felipepalma14.tap2transfer.domain.model.AccountData

sealed class CommandResult {
    data class SelectSent(val data: ByteArray) : CommandResult() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is SelectSent) return false
            return data.contentEquals(other.data)
        }
        override fun hashCode(): Int = data.contentHashCode()
    }
    
    data class SessionInitialized(val sessionId: String) : CommandResult()
    
    data object WaitingConfirmation : CommandResult()
    
    data class AccountReceived(val data: AccountData) : CommandResult()
    
    data class Error(val message: String) : CommandResult()
}
