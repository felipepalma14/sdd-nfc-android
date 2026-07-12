package com.felipepalma14.tap2transfer.data.nfc.protocol.reader

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import com.felipepalma14.tap2transfer.data.nfc.protocol.NfcCommand

class SelectAidCommand(private val aid: ByteArray) : NfcCommand {
    override val insCode: Byte = 0x01

    override fun toApdu(): ByteArray {
        return byteArrayOf(
            0x00, // CLA
            0xA4.toByte(), // INS (SELECT)
            0x04, // P1 (select by name)
            0x00, // P2
            aid.size.toByte(), // Lc
            *aid, // Data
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
            CommandResult.SelectSent(data)
        } else {
            CommandResult.Error("SELECT failed: SW=${sw1.toInt().toHexString()}${sw2.toInt().toHexString()}")
        }
    }
    
    private fun Int.toHexString(): String = toString(16).uppercase().padStart(2, '0')
}
