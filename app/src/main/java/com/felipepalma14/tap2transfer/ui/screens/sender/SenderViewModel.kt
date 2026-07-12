package com.felipepalma14.tap2transfer.ui.screens.sender

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.felipepalma14.tap2transfer.data.local.SettingsDataStore
import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import com.felipepalma14.tap2transfer.data.nfc.reader.NfcReaderService
import com.felipepalma14.tap2transfer.domain.usecase.StartTransferUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SenderViewModel @Inject constructor(
    private val startTransferUseCase: StartTransferUseCase,
    private val stateMapper: StateMapper,
    private val settingsDataStore: SettingsDataStore,
    private val readerService: NfcReaderService
) : ViewModel() {

    companion object {
        private const val TAG = "SenderViewModel"
    }

    private val _uiState = MutableStateFlow<NfcState>(NfcState.Idle)
    val uiState: StateFlow<NfcState> = _uiState.asStateFlow()

    private val _countdown = MutableStateFlow(0L)
    val countdown: StateFlow<Long> = _countdown.asStateFlow()

    private val _defaultAmount = MutableStateFlow("")
    val defaultAmount: StateFlow<String> = _defaultAmount.asStateFlow()

    private var transferJob: Job? = null
    private var countdownJob: Job? = null

    init {
        Log.d(TAG, "ViewModel initialized")
        loadDefaultAmount()
    }

    private fun loadDefaultAmount() {
        viewModelScope.launch {
            val amount = settingsDataStore.amount.first()
            _defaultAmount.value = if (amount > 0.0) amount.toString() else ""
            Log.d(TAG, "Default amount loaded: ${_defaultAmount.value}")
        }
    }

    fun enableReaderMode(activity: Activity) {
        Log.d(TAG, "Enabling NFC reader mode")
        readerService.enableReaderMode(activity)
    }

    fun disableReaderMode(activity: Activity) {
        Log.d(TAG, "Disabling NFC reader mode")
        readerService.disableReaderMode(activity)
    }

    @OptIn(FlowPreview::class)
    fun startTransfer(amount: Double) {
        Log.i(TAG, "Starting transfer: amount=$amount")
        transferJob?.cancel()
        countdownJob?.cancel()

        _uiState.value = NfcState.Connecting

        transferJob = viewModelScope.launch {
            startTransferUseCase(amount)
                .debounce(300.milliseconds)
                .onEach { result ->
                    val newState = stateMapper.mapToNfcState(result)
                    Log.d(TAG, "Transfer result: $result -> state: $newState")
                    _uiState.value = newState

                    when (result) {
                        is CommandResult.Error -> {
                            Log.e(TAG, "Transfer error: ${result.message}")
                            countdownJob?.cancel()
                        }
                        is CommandResult.AccountReceived -> {
                            Log.i(TAG, "Transfer complete: agency=${result.data.agency}, account=${result.data.account}")
                            countdownJob?.cancel()
                        }
                        else -> { /* Continue */ }
                    }
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    Log.e(TAG, "Transfer exception", e)
                    _uiState.value = NfcState.Error(e.message ?: "Unknown error")
                    countdownJob?.cancel()
                }
                .collect { }
        }

        startCountdown()
    }

    private fun startCountdown() {
        countdownJob = viewModelScope.launch {
            var remaining = 50L
            while (remaining > 0) {
                _countdown.value = remaining
                delay(1000)
                remaining--
            }
            _countdown.value = 0
            Log.w(TAG, "Transfer timeout")
            _uiState.value = NfcState.Error("Timeout")
        }
    }

    fun resetState() {
        Log.d(TAG, "Resetting state")
        transferJob?.cancel()
        countdownJob?.cancel()
        _uiState.value = NfcState.Idle
        _countdown.value = 0
    }

    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "ViewModel cleared")
        transferJob?.cancel()
        countdownJob?.cancel()
    }
}
