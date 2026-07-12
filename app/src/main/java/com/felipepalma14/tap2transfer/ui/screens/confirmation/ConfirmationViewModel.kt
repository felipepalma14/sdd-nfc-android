package com.felipepalma14.tap2transfer.ui.screens.confirmation

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.felipepalma14.tap2transfer.data.local.SettingsDataStore
import com.felipepalma14.tap2transfer.domain.repository.ConfirmationStateHolder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConfirmationUiState(
    val amount: Double = 0.0,
    val agency: String = "",
    val account: String = "",
    val holderName: String = "",
    val sessionId: String = ""
)

@HiltViewModel
class ConfirmationViewModel @Inject constructor(
    private val confirmationStateHolder: ConfirmationStateHolder,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    companion object {
        private const val TAG = "ConfirmationViewModel"
    }

    var uiState by mutableStateOf(ConfirmationUiState())
        private set

    fun init(sessionId: String, amount: Double) {
        Log.d(TAG, "init: sessionId=$sessionId, amount=$amount")
        uiState = uiState.copy(sessionId = sessionId, amount = amount)
        loadAccountData()
    }

    private fun loadAccountData() {
        viewModelScope.launch {
            val agency = settingsDataStore.agency.first()
            val account = settingsDataStore.account.first()
            val holderName = settingsDataStore.holderName.first()
            uiState = uiState.copy(
                agency = agency,
                account = account,
                holderName = holderName
            )
            Log.d(TAG, "Account data loaded: agency=$agency, account=$account")
        }
    }

    fun confirm() {
        Log.i(TAG, "Confirming transfer: sessionId=${uiState.sessionId}")
        confirmationStateHolder.confirm(
            agency = uiState.agency,
            account = uiState.account,
            holderName = uiState.holderName
        )
    }

    fun cancel() {
        Log.i(TAG, "Cancelling transfer: sessionId=${uiState.sessionId}")
        confirmationStateHolder.cancel()
    }
}
