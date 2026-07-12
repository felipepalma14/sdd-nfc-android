package com.felipepalma14.tap2transfer.data.nfc.protocol.reader

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import com.felipepalma14.tap2transfer.data.nfc.protocol.NfcCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.StatusRequest
import com.felipepalma14.tap2transfer.data.nfc.protocol.StatusResponse
import com.felipepalma14.tap2transfer.domain.model.AccountData
import kotlinx.serialization.json.Json
import kotlinx.coroutines.CancellationException

class GetStatusCommand(val sessionId: String) : NfcCommand {
    override val insCode: Byte = 0x11

    override fun toApdu(): ByteArray {
        val request = StatusRequest(sessionId)
        val json = Json.encodeToString(StatusRequest.serializer(), request)
        val data = json.toByteArray(Charsets.UTF_8)
        
        return byteArrayOf(
            0x80.toByte(), // CLA (proprietary)
            0x11, // INS (GET_STATUS)
            0x00, // P1
            0x00, // P2
            data.size.toByte(), // Lc
            *data, // Data
            0x00 // Le
        )
    }

    override fun parseResponse(response: ByteArray): CommandResult {
        if (response.size < 2) {
            return CommandResult.Error("Invalid response length")
        }
        
        val data = response.sliceArray(0 until response.size - 2)
        val sw1 = response[response.size - 2]
        val sw2 = response[response.size - 1]
        
        if (sw1 != 0x90.toByte() || sw2 != 0x00.toByte()) {
            val errorMsg = try {
                val json = String(data, Charsets.UTF_8)
                val error = Json.decodeFromString(com.felipepalma14.tap2transfer.data.nfc.protocol.ErrorResponse.serializer(), json)
                error.message
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                "GET_STATUS failed: SW=${sw1.toInt().toHexString()}${sw2.toInt().toHexString()}"
            }
            return CommandResult.Error(errorMsg)
        }
        
        return try {
            val json = String(data, Charsets.UTF_8)
            val result = Json.decodeFromString(StatusResponse.serializer(), json)
            
            when (result.status) {
                "CONFIRMED" -> {
                    val accountData = AccountData(
                        agency = result.agency ?: "",
                        account = result.account ?: "",
                        holderName = result.holderName ?: ""
                    )
                    CommandResult.AccountReceived(accountData)
                }
                "WAITING" -> CommandResult.WaitingConfirmation
                else -> CommandResult.Error("Unexpected status: ${result.status}")
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            CommandResult.Error("Failed to parse status response: ${e.message}")
        }
    }
    
    private fun Int.toHexString(): String = toString(16).uppercase().padStart(2, '0')
}
