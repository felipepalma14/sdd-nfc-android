package com.felipepalma14.tap2transfer.ui.screens.receiver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ReceiverScreen(
    viewModel: ReceiverViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReceiverContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack
    )
}
