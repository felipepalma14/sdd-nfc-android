package com.felipepalma14.tap2transfer.data.nfc.protocol.reader

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import com.felipepalma14.tap2transfer.data.nfc.protocol.SessionAck
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InitSessionCommandTest {

    private val sessionId = "test-session-123"
    private val amount = 50.0
    private val command = InitSessionCommand(sessionId, amount)

    @Test
    fun `insCode is 0x10`() {
        assertEquals(0x10.toByte(), command.insCode)
    }

    @Test
    fun `toApdu returns valid APDU with proprietary CLA`() {
        val apdu = command.toApdu()

        assertEquals(0x80.toByte(), apdu[0]) // CLA (proprietary)
        assertEquals(0x10.toByte(), apdu[1]) // INS (INIT_SESSION)
    }

    @Test
    fun `parseResponse with SW 9000 and valid JSON returns SessionInitialized`() {
        val responseJson = SessionAck(sessionId, "READY")
        val json = Json.encodeToString(SessionAck.serializer(), responseJson)
        val data = json.toByteArray(Charsets.UTF_8)
        val response = data + byteArrayOf(0x90.toByte(), 0x00)

        val result = command.parseResponse(response)

        assertTrue(result is CommandResult.SessionInitialized)
        assertEquals(sessionId, (result as CommandResult.SessionInitialized).sessionId)
    }

    @Test
    fun `parseResponse with error SW returns Error`() {
        val response = byteArrayOf(0x6F.toByte(), 0x00)
        val result = command.parseResponse(response)

        assertTrue(result is CommandResult.Error)
    }

    @Test
    fun `parseResponse with invalid JSON returns Error`() {
        val data = "invalid json".toByteArray(Charsets.UTF_8)
        val response = data + byteArrayOf(0x90.toByte(), 0x00)

        val result = command.parseResponse(response)

        assertTrue(result is CommandResult.Error)
    }
}
