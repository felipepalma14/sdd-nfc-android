package com.felipepalma14.tap2transfer.data.nfc.protocol.reader

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import com.felipepalma14.tap2transfer.data.nfc.protocol.NfcCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.SessionAck
import com.felipepalma14.tap2transfer.domain.model.TransferSession
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

class InitSessionCommand(
    val sessionId: String,
    val amount: Double
) : NfcCommand {
    override val insCode: Byte = 0x10

    override fun toApdu(): ByteArray {
        val session = TransferSession(sessionId, amount)
        val json = Json.encodeToString(TransferSession.serializer(), session)
        val data = json.toByteArray(Charsets.UTF_8)
        
        return byteArrayOf(
            0x80.toByte(), // CLA (proprietary)
            0x10, // INS (INIT_SESSION)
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
            try {
                val json = String(data, Charsets.UTF_8)
                val result = Json.decodeFromString(SessionAck.serializer(), json)
                CommandResult.SessionInitialized(result.sessionId)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                CommandResult.Error("Failed to parse session response: ${e.message}")
            }
        } else {
            CommandResult.Error("INIT_SESSION failed: SW=${sw1.toInt().toHexString()}${sw2.toInt().toHexString()}")
        }
    }
    
    private fun Int.toHexString(): String = toString(16).uppercase().padStart(2, '0')
}
