package com.felipepalma14.tap2transfer.data.nfc.protocol

interface NfcTransport {
    suspend fun connect()
    suspend fun send(data: ByteArray): ByteArray
    fun close()
}
