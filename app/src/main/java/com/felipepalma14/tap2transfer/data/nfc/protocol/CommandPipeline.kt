package com.felipepalma14.tap2transfer.data.nfc.protocol

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommandPipeline @Inject constructor(
    private val transport: NfcTransport
) {

    companion object {
        private const val TAG = "CommandPipeline"
    }

    private var isConnected = false

    fun disconnect() {
        Log.d(TAG, "Disconnecting transport")
        transport.close()
        isConnected = false
    }

    suspend fun sendCommand(command: NfcCommand): CommandResult = withContext(Dispatchers.IO) {
        try {
            if (!isConnected) {
                Log.d(TAG, "Connecting transport for command: ${command.javaClass.simpleName}")
                transport.connect()
                isConnected = true
            }

            val apdu = command.toApdu()
            Log.d(TAG, "Sending APDU: ${apdu.toHexString()}")
            val response = transport.send(apdu)
            Log.d(TAG, "Received response: ${response.toHexString()}")

            val result = command.parseResponse(response)
            Log.d(TAG, "Parsed result: $result")
            result
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e(TAG, "Command failed: ${command.javaClass.simpleName}", e)
            CommandResult.Error(e.message ?: "Unknown error")
        }
    }

    private fun ByteArray.toHexString(): String {
        return joinToString(" ") { String.format("%02X", it) }
    }
}
