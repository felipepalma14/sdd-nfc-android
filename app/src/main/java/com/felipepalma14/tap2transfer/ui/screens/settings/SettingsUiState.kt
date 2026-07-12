package com.felipepalma14.tap2transfer.ui.screens.settings

data class SettingsUiState(
    val isSenderMode: Boolean = true,
    val amount: Double = 0.0,
    val agency: String = "",
    val account: String = "",
    val holderName: String = ""
)
