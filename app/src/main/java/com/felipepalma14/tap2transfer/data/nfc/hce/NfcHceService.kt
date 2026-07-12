package com.felipepalma14.tap2transfer.data.nfc.hce

import android.content.Intent
import android.nfc.cardemulation.HostApduService
import android.util.Log
import com.felipepalma14.tap2transfer.data.nfc.protocol.ApduParser
import com.felipepalma14.tap2transfer.data.nfc.protocol.ResponseFactory
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.GetStatusCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.EndSessionCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.InitSessionCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.SelectAidCommand
import com.felipepalma14.tap2transfer.ui.screens.confirmation.ConfirmationActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NfcHceService : HostApduService() {

    companion object {
        private const val TAG = "NfcHceService"
        private val AID = byteArrayOf(0xF0.toByte(), 0x00, 0x00, 0x00, 0x01, 0x01, 0x02)
        private const val EXTRA_SESSION_ID = "session_id"
        private const val EXTRA_AMOUNT = "amount"
    }

    @Inject
    lateinit var commandHandler: CommandHandler

    override fun processCommandApdu(commandApdu: ByteArray?, extras: android.os.Bundle?): ByteArray {
        if (commandApdu == null) {
            Log.w(TAG, "Received null command APDU")
            return ResponseFactory.error("Invalid command")
        }

        Log.d(TAG, "Processing APDU: ${commandApdu.toHexString()}")

        val command = ApduParser.parse(commandApdu)

        return when (command) {
            is SelectAidCommand -> {
                Log.d(TAG, "SELECT AID command received")
                commandHandler.handleSelectAid(AID)
            }
            is InitSessionCommand -> {
                Log.d(TAG, "INIT_SESSION: sessionId=${command.sessionId}, amount=${command.amount}")
                val response = commandHandler.handleInitSession(command.sessionId, command.amount)
                launchConfirmationActivity(command.sessionId, command.amount)
                response
            }
            is GetStatusCommand -> {
                Log.d(TAG, "GET_STATUS: sessionId=${command.sessionId}")
                commandHandler.handleGetStatus(command.sessionId)
            }
            is EndSessionCommand -> {
                Log.d(TAG, "END_SESSION: sessionId=${command.sessionId}")
                commandHandler.handleEndSession(command.sessionId)
            }
            else -> {
                Log.w(TAG, "Unsupported command: ${command.javaClass.simpleName}")
                ResponseFactory.error("Instruction code not supported")
            }
        }
    }

    override fun onDeactivated(reason: Int) {
        Log.d(TAG, "Deactivated: reason=$reason")
        commandHandler.cleanup()
    }

    private fun launchConfirmationActivity(sessionId: String, amount: Double) {
        val intent = Intent(this, ConfirmationActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(EXTRA_SESSION_ID, sessionId)
            putExtra(EXTRA_AMOUNT, amount)
        }
        startActivity(intent)
    }

    private fun ByteArray.toHexString(): String {
        return joinToString(" ") { String.format("%02X", it) }
    }
}
