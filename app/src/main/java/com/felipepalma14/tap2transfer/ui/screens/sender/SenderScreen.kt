package com.felipepalma14.tap2transfer.ui.screens.sender

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SenderScreen(
    viewModel: SenderViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val countdown by viewModel.countdown.collectAsStateWithLifecycle()
    val defaultAmount by viewModel.defaultAmount.collectAsStateWithLifecycle()

    var amount by rememberSaveable { mutableStateOf(defaultAmount) }

    val activity = LocalActivity.current as? Activity

    DisposableEffect(activity) {
        if (activity != null) {
            viewModel.enableReaderMode(activity)
        }
        onDispose {
            if (activity != null) {
                viewModel.disableReaderMode(activity)
            }
        }
    }

    SenderContent(
        uiState = uiState,
        amount = amount,
        countdown = countdown,
        onAmountChange = { amount = it },
        onStartTransfer = {
            val amountValue = amount.toDoubleOrNull() ?: 0.0
            if (amountValue > 0.0) {
                viewModel.startTransfer(amountValue)
            }
        },
        onRetry = { viewModel.resetState() },
        onNavigateBack = onNavigateBack
    )
}
