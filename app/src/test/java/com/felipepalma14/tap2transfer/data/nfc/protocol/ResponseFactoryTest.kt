package com.felipepalma14.tap2transfer.data.nfc.protocol

import com.felipepalma14.tap2transfer.domain.model.AccountData
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResponseFactoryTest {

    @Test
    fun `fci returns FCI template with AID`() {
        val aid = byteArrayOf(0xF0.toByte(), 0x00, 0x00, 0x00, 0x01, 0x01, 0x02)
        val response = ResponseFactory.fci(aid)

        assertEquals(0x6F.toByte(), response[0]) // FCI Template tag
        assertEquals(0x90.toByte(), response[response.size - 2]) // SW1
        assertEquals(0x00.toByte(), response[response.size - 1]) // SW2
    }

    @Test
    fun `sessionReady returns JSON with READY status`() {
        val response = ResponseFactory.sessionReady("test-session")
        val data = response.sliceArray(0 until response.size - 2)
        val json = String(data, Charsets.UTF_8)
        val result = Json.decodeFromString(SessionAck.serializer(), json)

        assertEquals("test-session", result.sessionId)
        assertEquals("READY", result.status)
    }

    @Test
    fun `waiting returns JSON with WAITING status`() {
        val response = ResponseFactory.waiting()
        val data = response.sliceArray(0 until response.size - 2)
        val json = String(data, Charsets.UTF_8)
        val result = Json.decodeFromString(StatusResponse.serializer(), json)

        assertEquals("WAITING", result.status)
    }

    @Test
    fun `accountData returns JSON with CONFIRMED status and account data`() {
        val accountData = AccountData("0001", "12345-6", "John Doe")
        val response = ResponseFactory.accountData(accountData)
        val data = response.sliceArray(0 until response.size - 2)
        val json = String(data, Charsets.UTF_8)
        val result = Json.decodeFromString(StatusResponse.serializer(), json)

        assertEquals("CONFIRMED", result.status)
        assertEquals("0001", result.agency)
        assertEquals("12345-6", result.account)
        assertEquals("John Doe", result.holderName)
    }

    @Test
    fun `ack returns JSON with CLEANED status`() {
        val response = ResponseFactory.ack()
        val data = response.sliceArray(0 until response.size - 2)
        val json = String(data, Charsets.UTF_8)
        val result = Json.decodeFromString(AckResponse.serializer(), json)

        assertEquals("CLEANED", result.status)
    }

    @Test
    fun `error returns JSON with error message and error SW`() {
        val response = ResponseFactory.error("Test error")
        val data = response.sliceArray(0 until response.size - 2)
        val json = String(data, Charsets.UTF_8)
        val result = Json.decodeFromString(ErrorResponse.serializer(), json)

        assertEquals("Test error", result.message)
        assertEquals(0x6F.toByte(), response[response.size - 2]) // SW1
        assertEquals(0x00.toByte(), response[response.size - 1]) // SW2
    }
}
