package com.felipepalma14.tap2transfer.ui.screens.confirmation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.felipepalma14.tap2transfer.ui.theme.Tap2TransferTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ConfirmationActivity : ComponentActivity() {

    companion object {
        const val EXTRA_SESSION_ID = "session_id"
        const val EXTRA_AMOUNT = "amount"
    }

    private val viewModel: ConfirmationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionId = intent.getStringExtra(EXTRA_SESSION_ID) ?: ""
        val amount = intent.getDoubleExtra(EXTRA_AMOUNT, 0.0)

        viewModel.init(sessionId, amount)

        setContent {
            Tap2TransferTheme {
                ConfirmationContent(
                    uiState = viewModel.uiState,
                    onConfirm = { viewModel.confirm() },
                    onCancel = { viewModel.cancel() }
                )
            }
        }
    }
}
