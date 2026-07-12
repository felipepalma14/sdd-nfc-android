package com.felipepalma14.tap2transfer.data.nfc.reader

import android.app.Activity
import android.nfc.NfcAdapter
import android.nfc.tech.IsoDep
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NfcReaderService @Inject constructor(
    private val readerTransport: NfcReaderTransport
) {

    companion object {
        private const val TAG = "NfcReaderService"
    }

    private var nfcAdapter: NfcAdapter? = null

    @Suppress("DEPRECATION")
    fun enableReaderMode(activity: Activity) {
        nfcAdapter = NfcAdapter.getDefaultAdapter(activity)

        nfcAdapter?.let { adapter ->
            val flags = NfcAdapter.FLAG_READER_NFC_A or
                    NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK or
                    NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS

            adapter.enableReaderMode(
                activity,
                { tag ->
                    Log.d(TAG, "HCE card discovered")
                    val isoDep = IsoDep.get(tag)
                    if (isoDep != null) {
                        readerTransport.setTag(tag)
                        Log.d(TAG, "IsoDep transport ready")
                    } else {
                        Log.w(TAG, "HCE card does not support IsoDep")
                    }
                },
                flags,
                null
            )
            Log.d(TAG, "Reader mode enabled with flags: $flags")
        } ?: Log.w(TAG, "NFC not supported on this device")
    }

    @Suppress("DEPRECATION")
    fun disableReaderMode(activity: Activity) {
        nfcAdapter?.disableReaderMode(activity)
        Log.d(TAG, "Reader mode disabled")
    }
}
