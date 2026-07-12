package com.felipepalma14.tap2transfer.data.repository

import android.util.Log
import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandPipeline
import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.GetStatusCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.InitSessionCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.SelectAidCommand
import com.felipepalma14.tap2transfer.domain.repository.NfcRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class NfcRepositoryImpl @Inject constructor(
    private val pipeline: CommandPipeline
) : NfcRepository {

    companion object {
        private const val TAG = "NfcRepositoryImpl"
    }

    private val aid = byteArrayOf(0xF0.toByte(), 0x00, 0x00, 0x00, 0x01, 0x01, 0x02)

    override fun startTransfer(amount: Double): Flow<CommandResult> = flow {
        val sessionId = UUID.randomUUID().toString()
        Log.i(TAG, "Starting transfer: sessionId=$sessionId, amount=$amount")

        Log.d(TAG, "Sending SELECT AID")
        val selectResult = pipeline.sendCommand(SelectAidCommand(aid))
        emit(selectResult)

        if (selectResult is CommandResult.Error) {
            Log.e(TAG, "SELECT AID failed: ${selectResult.message}")
            return@flow
        }

        Log.d(TAG, "Sending INIT SESSION: sessionId=$sessionId")
        val initResult = pipeline.sendCommand(InitSessionCommand(sessionId, amount))
        emit(initResult)

        if (initResult is CommandResult.Error) {
            Log.e(TAG, "INIT SESSION failed: ${initResult.message}")
            return@flow
        }

        Log.d(TAG, "Session initialized, polling for confirmation...")
        var confirmed = false
        while (!confirmed) {
            delay(1000.milliseconds)

            val statusResult = pipeline.sendCommand(GetStatusCommand(sessionId))
            emit(statusResult)

            when (statusResult) {
                is CommandResult.AccountReceived -> {
                    Log.i(TAG, "Transfer confirmed: sessionId=$sessionId")
                    confirmed = true
                    pipeline.disconnect()
                }
                is CommandResult.Error -> {
                    Log.e(TAG, "Status check failed: ${statusResult.message}")
                    confirmed = true
                    pipeline.disconnect()
                }
                else -> continue
            }
        }
        Log.d(TAG, "Transfer flow completed: sessionId=$sessionId")
    }
}
