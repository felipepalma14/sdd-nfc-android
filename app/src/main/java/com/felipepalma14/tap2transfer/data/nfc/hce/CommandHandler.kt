package com.felipepalma14.tap2transfer.data.nfc.hce

import android.util.Log
import com.felipepalma14.tap2transfer.data.nfc.protocol.ResponseFactory
import com.felipepalma14.tap2transfer.domain.model.AccountData
import com.felipepalma14.tap2transfer.domain.repository.ConfirmationStateHolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommandHandler @Inject constructor(
    private val confirmationStateHolder: ConfirmationStateHolder
) {

    companion object {
        private const val TAG = "CommandHandler"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var currentSessionId: String? = null
    private var accountData: AccountData? = null

    init {
        scope.launch {
            confirmationStateHolder.state.collectLatest { state ->
                when (state) {
                    is com.felipepalma14.tap2transfer.domain.model.ConfirmationState.Confirmed -> {
                        Log.d(TAG, "Confirmation state: CONFIRMED (agency=${state.agency}, account=${state.account})")
                        accountData = AccountData(
                            agency = state.agency,
                            account = state.account,
                            holderName = state.holderName
                        )
                    }
                    is com.felipepalma14.tap2transfer.domain.model.ConfirmationState.Cancelled -> {
                        Log.d(TAG, "Confirmation state: CANCELLED")
                        accountData = null
                    }
                    else -> { /* No action */ }
                }
            }
        }
    }

    fun handleSelectAid(aid: ByteArray): ByteArray {
        Log.d(TAG, "handleSelectAid: ${aid.toHexString()}")
        return ResponseFactory.fci(aid)
    }

    fun handleInitSession(sessionId: String, amount: Double): ByteArray {
        Log.i(TAG, "handleInitSession: sessionId=$sessionId, amount=$amount")
        currentSessionId = sessionId
        confirmationStateHolder.waiting(sessionId, amount)
        return ResponseFactory.sessionReady(sessionId)
    }

    fun handleGetStatus(sessionId: String): ByteArray {
        Log.d(TAG, "handleGetStatus: sessionId=$sessionId, currentSession=$currentSessionId")
        return if (sessionId == currentSessionId) {
            val state = confirmationStateHolder.currentState
            when (state) {
                is com.felipepalma14.tap2transfer.domain.model.ConfirmationState.Confirmed -> {
                    Log.d(TAG, "Status: CONFIRMED, returning account data")
                    ResponseFactory.accountData(
                        AccountData(
                            agency = state.agency,
                            account = state.account,
                            holderName = state.holderName
                        )
                    )
                }
                is com.felipepalma14.tap2transfer.domain.model.ConfirmationState.Cancelled -> {
                    Log.d(TAG, "Status: CANCELLED")
                    ResponseFactory.error("Transfer cancelled")
                }
                else -> {
                    Log.d(TAG, "Status: WAITING")
                    ResponseFactory.waiting()
                }
            }
        } else {
            Log.w(TAG, "Invalid session: requested=$sessionId, expected=$currentSessionId")
            ResponseFactory.error("Invalid session")
        }
    }

    fun handleEndSession(sessionId: String): ByteArray {
        Log.i(TAG, "handleEndSession: sessionId=$sessionId")
        return if (sessionId == currentSessionId) {
            cleanup()
            ResponseFactory.ack()
        } else {
            ResponseFactory.error("Invalid session")
        }
    }

    fun cleanup() {
        Log.d(TAG, "cleanup: clearing session=$currentSessionId")
        currentSessionId = null
        accountData = null
        confirmationStateHolder.cleanup()
    }

    private fun ByteArray.toHexString(): String {
        return joinToString(" ") { String.format("%02X", it) }
    }
}
