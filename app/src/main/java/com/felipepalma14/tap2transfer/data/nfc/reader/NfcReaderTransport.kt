package com.felipepalma14.tap2transfer.data.nfc.reader

import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.util.Log
import com.felipepalma14.tap2transfer.data.nfc.protocol.NfcTransport
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NfcReaderTransport @Inject constructor() : NfcTransport {

    companion object {
        private const val TAG = "NfcReaderTransport"
    }

    private var isoDep: IsoDep? = null
    private var tagDeferred = CompletableDeferred<Unit>()

    override suspend fun connect() {
        Log.d(TAG, "Waiting for HCE card discovery...")
        withContext(Dispatchers.IO) {
            tagDeferred.await()
            isoDep?.connect() ?: throw IllegalStateException("IsoDep not available after tag discovery")
            Log.d(TAG, "IsoDep connected")
        }
    }

    override suspend fun send(data: ByteArray): ByteArray = withContext(Dispatchers.IO) {
        Log.d(TAG, "Transceiving: ${data.toHexString()}")
        val response = isoDep?.transceive(data) ?: throw IllegalStateException("Not connected")
        Log.d(TAG, "Response: ${response.toHexString()}")
        response
    }

    override fun close() {
        Log.d(TAG, "Closing IsoDep connection")
        try {
            isoDep?.close()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.w(TAG, "Close error (ignored): ${e.message}")
        }
        isoDep = null
        tagDeferred = CompletableDeferred()
    }

    fun setTag(tag: Tag) {
        Log.i(TAG, "HCE card discovered, setting IsoDep transport")
        isoDep = IsoDep.get(tag)
        tagDeferred.complete(Unit)
    }

    private fun ByteArray.toHexString(): String {
        return joinToString(" ") { String.format("%02X", it) }
    }
}
