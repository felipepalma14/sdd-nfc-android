package com.felipepalma14.tap2transfer.data.nfc.protocol.reader

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import com.felipepalma14.tap2transfer.data.nfc.protocol.StatusResponse
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetStatusCommandTest {

    private val sessionId = "test-session-123"
    private val command = GetStatusCommand(sessionId)

    @Test
    fun `insCode is 0x11`() {
        assertEquals(0x11.toByte(), command.insCode)
    }

    @Test
    fun `toApdu returns valid APDU with proprietary CLA`() {
        val apdu = command.toApdu()

        assertEquals(0x80.toByte(), apdu[0]) // CLA (proprietary)
        assertEquals(0x11.toByte(), apdu[1]) // INS (GET_STATUS)
    }

    @Test
    fun `parseResponse with CONFIRMED status returns AccountReceived`() {
        val responseJson = StatusResponse(
            status = "CONFIRMED",
            agency = "0001",
            account = "12345-6",
            holderName = "John Doe"
        )
        val json = Json.encodeToString(StatusResponse.serializer(), responseJson)
        val data = json.toByteArray(Charsets.UTF_8)
        val response = data + byteArrayOf(0x90.toByte(), 0x00)

        val result = command.parseResponse(response)

        assertTrue(result is CommandResult.AccountReceived)
        val accountData = (result as CommandResult.AccountReceived).data
        assertEquals("0001", accountData.agency)
        assertEquals("12345-6", accountData.account)
        assertEquals("John Doe", accountData.holderName)
    }

    @Test
    fun `parseResponse with WAITING status returns WaitingConfirmation`() {
        val responseJson = StatusResponse(status = "WAITING")
        val json = Json.encodeToString(StatusResponse.serializer(), responseJson)
        val data = json.toByteArray(Charsets.UTF_8)
        val response = data + byteArrayOf(0x90.toByte(), 0x00)

        val result = command.parseResponse(response)

        assertTrue(result is CommandResult.WaitingConfirmation)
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
