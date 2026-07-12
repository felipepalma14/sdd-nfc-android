package com.felipepalma14.tap2transfer.data.nfc.protocol.reader

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SelectAidCommandTest {

    private val command = SelectAidCommand(
        byteArrayOf(0xF0.toByte(), 0x00, 0x00, 0x00, 0x01, 0x01, 0x02)
    )

    @Test
    fun `insCode is 0x01`() {
        assertEquals(0x01.toByte(), command.insCode)
    }

    @Test
    fun `toApdu returns valid APDU with SELECT INS`() {
        val apdu = command.toApdu()

        assertEquals(0x00.toByte(), apdu[0]) // CLA
        assertEquals(0xA4.toByte(), apdu[1]) // INS (SELECT)
        assertEquals(0x04.toByte(), apdu[2]) // P1
        assertEquals(0x00.toByte(), apdu[3]) // P2
    }

    @Test
    fun `parseResponse with SW 9000 returns SelectSent`() {
        val response = byteArrayOf(0x90.toByte(), 0x00)
        val result = command.parseResponse(response)

        assertTrue(result is CommandResult.SelectSent)
    }

    @Test
    fun `parseResponse with error SW returns Error`() {
        val response = byteArrayOf(0x6A.toByte(), 0x82.toByte())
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
