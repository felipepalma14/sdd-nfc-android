package com.felipepalma14.tap2transfer.data.nfc.protocol

import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.GetStatusCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.InitSessionCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.SelectAidCommand
import com.felipepalma14.tap2transfer.domain.model.TransferSession
import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test

class ApduParserTest {

    @Test
    fun `parse SELECT command returns SelectAidCommand`() {
        val aid = byteArrayOf(0xF0.toByte(), 0x00, 0x00, 0x00, 0x01, 0x01, 0x02)
        val apdu = byteArrayOf(
            0x00, // CLA
            0xA4.toByte(), // INS (SELECT)
            0x04, // P1
            0x00, // P2
            aid.size.toByte(), // Lc
            *aid, // Data
            0x00 // Le
        )

        val command = ApduParser.parse(apdu)

        assertTrue(command is SelectAidCommand)
    }

    @Test
    fun `parse INIT_SESSION command returns InitSessionCommand`() {
        val session = TransferSession("test-123", 50.0)
        val json = Json.encodeToString(TransferSession.serializer(), session)
        val data = json.toByteArray(Charsets.UTF_8)
        val apdu = byteArrayOf(
            0x80.toByte(), // CLA (proprietary)
            0x10, // INS (INIT_SESSION)
            0x00, // P1
            0x00, // P2
            data.size.toByte(), // Lc
            *data, // Data
            0x00 // Le
        )

        val command = ApduParser.parse(apdu)

        assertTrue(command is InitSessionCommand)
    }

    @Test
    fun `parse GET_STATUS command returns GetStatusCommand`() {
        val request = StatusRequest("test-123")
        val json = Json.encodeToString(StatusRequest.serializer(), request)
        val data = json.toByteArray(Charsets.UTF_8)
        val apdu = byteArrayOf(
            0x80.toByte(), // CLA (proprietary)
            0x11, // INS (GET_STATUS)
            0x00, // P1
            0x00, // P2
            data.size.toByte(), // Lc
            *data, // Data
            0x00 // Le
        )

        val command = ApduParser.parse(apdu)

        assertTrue(command is GetStatusCommand)
    }

    @Test
    fun `parse unknown command returns UnknownCommand`() {
        val apdu = byteArrayOf(
            0x00, // CLA
            0xFF.toByte(), // INS (unknown)
            0x00, // P1
            0x00, // P2
            0x00 // Le
        )

        val command = ApduParser.parse(apdu)

        assertTrue(command is UnknownCommand)
    }

    @Test
    fun `parse too short APDU returns UnknownCommand`() {
        val apdu = byteArrayOf(0x00, 0xA4.toByte())

        val command = ApduParser.parse(apdu)

        assertTrue(command is UnknownCommand)
    }
}
