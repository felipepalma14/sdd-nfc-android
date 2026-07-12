package com.felipepalma14.tap2transfer.data.nfc.protocol

import com.felipepalma14.tap2transfer.domain.model.AccountData
import kotlinx.serialization.json.Json

object ResponseFactory {
    
    fun fci(aid: ByteArray): ByteArray {
        val fci = byteArrayOf(
            0x6F, // FCI Template
            (aid.size + 2).toByte(), // Length
            0x84.toByte(), // DF Name
            aid.size.toByte(), // Length
            *aid // AID
        )
        return fci + byteArrayOf(0x90.toByte(), 0x00)
    }
    
    fun sessionReady(sessionId: String): ByteArray {
        val response = SessionAck(sessionId, "READY")
        val json = Json.encodeToString(SessionAck.serializer(), response)
        val data = json.toByteArray(Charsets.UTF_8)
        return data + byteArrayOf(0x90.toByte(), 0x00)
    }
    
    fun waiting(): ByteArray {
        val response = StatusResponse(status = "WAITING")
        val json = Json.encodeToString(StatusResponse.serializer(), response)
        val data = json.toByteArray(Charsets.UTF_8)
        return data + byteArrayOf(0x90.toByte(), 0x00)
    }
    
    fun accountData(data: AccountData): ByteArray {
        val response = StatusResponse(
            status = "CONFIRMED",
            agency = data.agency,
            account = data.account,
            holderName = data.holderName
        )
        val json = Json.encodeToString(StatusResponse.serializer(), response)
        val bytes = json.toByteArray(Charsets.UTF_8)
        return bytes + byteArrayOf(0x90.toByte(), 0x00)
    }
    
    fun ack(): ByteArray {
        val response = AckResponse(status = "CLEANED")
        val json = Json.encodeToString(AckResponse.serializer(), response)
        val data = json.toByteArray(Charsets.UTF_8)
        return data + byteArrayOf(0x90.toByte(), 0x00)
    }
    
    fun error(message: String): ByteArray {
        val response = ErrorResponse(message = message)
        val json = Json.encodeToString(ErrorResponse.serializer(), response)
        val data = json.toByteArray(Charsets.UTF_8)
        return data + byteArrayOf(0x6F.toByte(), 0x00)
    }
}
