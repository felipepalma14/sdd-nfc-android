package com.felipepalma14.tap2transfer.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.felipepalma14.tap2transfer.data.local.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val isSender = settingsDataStore.isSenderMode.first()
            val amount = settingsDataStore.amount.first()
            val agency = settingsDataStore.agency.first()
            val account = settingsDataStore.account.first()
            val holderName = settingsDataStore.holderName.first()
            _uiState.value = SettingsUiState(
                isSenderMode = isSender,
                amount = amount,
                agency = agency,
                account = account,
                holderName = holderName
            )
        }
    }

    fun setSenderMode(isSender: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setSenderMode(isSender)
            _uiState.value = _uiState.value.copy(isSenderMode = isSender)
        }
    }

    fun setAmount(amount: Double) {
        viewModelScope.launch {
            settingsDataStore.setAmount(amount)
            _uiState.value = _uiState.value.copy(amount = amount)
        }
    }

    fun setAgency(agency: String) {
        viewModelScope.launch {
            settingsDataStore.setAgency(agency)
            _uiState.value = _uiState.value.copy(agency = agency)
        }
    }

    fun setAccount(account: String) {
        viewModelScope.launch {
            settingsDataStore.setAccount(account)
            _uiState.value = _uiState.value.copy(account = account)
        }
    }

    fun setHolderName(holderName: String) {
        viewModelScope.launch {
            settingsDataStore.setHolderName(holderName)
            _uiState.value = _uiState.value.copy(holderName = holderName)
        }
    }
}
