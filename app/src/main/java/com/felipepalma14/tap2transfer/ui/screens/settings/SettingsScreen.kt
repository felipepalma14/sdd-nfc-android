package com.felipepalma14.tap2transfer.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsContent(
        uiState = uiState,
        onSetSenderMode = { viewModel.setSenderMode(it) },
        onSetAmount = { viewModel.setAmount(it) },
        onSetAgency = { viewModel.setAgency(it) },
        onSetAccount = { viewModel.setAccount(it) },
        onSetHolderName = { viewModel.setHolderName(it) },
        onNavigateBack = onNavigateBack
    )
}
