package com.felipepalma14.tap2transfer.data.nfc.protocol

interface NfcCommand {
    val insCode: Byte
    fun toApdu(): ByteArray
    fun parseResponse(response: ByteArray): CommandResult
}
