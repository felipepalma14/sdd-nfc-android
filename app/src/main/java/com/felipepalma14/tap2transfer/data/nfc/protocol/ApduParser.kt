package com.felipepalma14.tap2transfer.data.nfc.protocol

import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.EndSessionCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.GetStatusCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.InitSessionCommand
import com.felipepalma14.tap2transfer.data.nfc.protocol.reader.SelectAidCommand
import com.felipepalma14.tap2transfer.domain.model.TransferSession
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

object ApduParser {
    
    private const val INS_SELECT: Byte = 0x01
    private const val INS_INIT_SESSION: Byte = 0x10
    private const val INS_GET_STATUS: Byte = 0x11
    private const val INS_END_SESSION: Byte = 0x12
    
    fun parse(apdu: ByteArray): NfcCommand {
        if (apdu.size < 4) {
            return UnknownCommand(apdu)
        }
        
        val ins = apdu[1]
        val data = if (apdu.size > 5) apdu.sliceArray(5 until apdu.size - 1) else byteArrayOf()
        
        return when (ins) {
            0xA4.toByte() -> {
                // Standard SELECT command
                val aid = data
                SelectAidCommand(aid)
            }
            INS_SELECT -> {
                val aid = data
                SelectAidCommand(aid)
            }
            INS_INIT_SESSION -> {
                try {
                    val json = String(data, Charsets.UTF_8)
                    val session = Json.decodeFromString(TransferSession.serializer(), json)
                    InitSessionCommand(session.sessionId, session.amount)
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    UnknownCommand(apdu)
                }
            }
            INS_GET_STATUS -> {
                try {
                    val json = String(data, Charsets.UTF_8)
                    val request = Json.decodeFromString(StatusRequest.serializer(), json)
                    GetStatusCommand(request.sessionId)
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    UnknownCommand(apdu)
                }
            }
            INS_END_SESSION -> {
                try {
                    val json = String(data, Charsets.UTF_8)
                    val request = Json.decodeFromString(EndSessionRequest.serializer(), json)
                    EndSessionCommand(request.sessionId, request.status)
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    UnknownCommand(apdu)
                }
            }
            else -> UnknownCommand(apdu)
        }
    }
}

class UnknownCommand(private val raw: ByteArray) : NfcCommand {
    override val insCode: Byte = 0x00
    
    override fun toApdu(): ByteArray = raw
    
    override fun parseResponse(response: ByteArray): CommandResult {
        return CommandResult.Error("Unknown command")
    }
}
