package com.felipepalma14.tap2transfer.data.nfc.protocol.reader

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EndSessionCommandTest {

    private val sessionId = "test-session-123"
    private val command = EndSessionCommand(sessionId, "SUCCESS")

    @Test
    fun `insCode is 0x12`() {
        assertEquals(0x12.toByte(), command.insCode)
    }

    @Test
    fun `toApdu returns valid APDU with proprietary CLA`() {
        val apdu = command.toApdu()

        assertEquals(0x80.toByte(), apdu[0]) // CLA (proprietary)
        assertEquals(0x12.toByte(), apdu[1]) // INS (END_SESSION)
    }

    @Test
    fun `parseResponse with SW 9000 returns SessionInitialized`() {
        val response = byteArrayOf(0x90.toByte(), 0x00)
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
    fun `parseResponse with too short response returns Error`() {
        val response = byteArrayOf(0x90.toByte())
        val result = command.parseResponse(response)

        assertTrue(result is CommandResult.Error)
    }
}
