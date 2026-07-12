package com.felipepalma14.tap2transfer.data.nfc.protocol.reader

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import com.felipepalma14.tap2transfer.data.nfc.protocol.EndSessionRequest
import com.felipepalma14.tap2transfer.data.nfc.protocol.NfcCommand
import kotlinx.serialization.json.Json

class EndSessionCommand(
    val sessionId: String,
    private val status: String
) : NfcCommand {
    override val insCode: Byte = 0x12

    override fun toApdu(): ByteArray {
        val request = EndSessionRequest(sessionId, status)
        val json = Json.encodeToString(EndSessionRequest.serializer(), request)
        val data = json.toByteArray(Charsets.UTF_8)
        
        return byteArrayOf(
            0x80.toByte(), // CLA (proprietary)
            0x12, // INS (END_SESSION)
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
        
        return if (sw1 == 0x90.toByte() && sw2 == 0x00.toByte()) {
            CommandResult.SessionInitialized(sessionId)
        } else {
            CommandResult.Error("END_SESSION failed: SW=${sw1.toInt().toHexString()}${sw2.toInt().toHexString()}")
        }
    }
    
    private fun Int.toHexString(): String = toString(16).uppercase().padStart(2, '0')
}
