package com.felipepalma14.tap2transfer.ui.screens.sender

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.felipepalma14.tap2transfer.domain.model.AccountData
import com.felipepalma14.tap2transfer.ui.components.PulsingAnimation
import com.felipepalma14.tap2transfer.ui.components.TimeoutCountdown
import com.felipepalma14.tap2transfer.ui.theme.ErrorRed
import com.felipepalma14.tap2transfer.ui.theme.Tap2TransferTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SenderContent(
    uiState: NfcState,
    amount: String,
    countdown: Long,
    onAmountChange: (String) -> Unit,
    onStartTransfer: () -> Unit,
    onRetry: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sender") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (uiState) {
                is NfcState.Idle -> IdleContent(
                    amount = amount,
                    onAmountChange = onAmountChange,
                    onStartTransfer = onStartTransfer
                )
                is NfcState.Connecting -> ConnectingContent(countdown = countdown)
                is NfcState.WaitingConfirmation -> WaitingContent(countdown = countdown)
                is NfcState.Success -> SuccessContent(data = uiState.data)
                is NfcState.Error -> ErrorContent(
                    message = uiState.message,
                    onRetry = onRetry
                )
            }
        }
    }
}

@Composable
internal fun IdleContent(
    amount: String,
    onAmountChange: (String) -> Unit,
    onStartTransfer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Ready to Send",
        style = MaterialTheme.typography.headlineMedium
    )
    Spacer(modifier = modifier.height(24.dp))
    OutlinedTextField(
        value = amount,
        onValueChange = onAmountChange,
        label = { Text("Amount") },
        prefix = { Text("R$ ") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
    Spacer(modifier = modifier.height(16.dp))
    Button(
        onClick = onStartTransfer,
        enabled = amount.toDoubleOrNull()?.let { it > 0.0 } == true,
        modifier = modifier.fillMaxWidth()
    ) {
        Text("Start Transfer")
    }
}

@Composable
internal fun ConnectingContent(
    countdown: Long,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Connecting...",
        style = MaterialTheme.typography.headlineMedium
    )
    Spacer(modifier = modifier.height(24.dp))
    PulsingAnimation()
    Spacer(modifier = modifier.height(16.dp))
    TimeoutCountdown(countdown = countdown)
}

@Composable
internal fun WaitingContent(
    countdown: Long,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Waiting for confirmation...",
        style = MaterialTheme.typography.headlineMedium
    )
    Spacer(modifier = modifier.height(16.dp))
    TimeoutCountdown(countdown = countdown)
}

@Composable
internal fun SuccessContent(
    data: AccountData,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Transfer Complete",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = modifier.height(24.dp))
    Text(
        text = "Agency: ${data.agency}",
        style = MaterialTheme.typography.bodyLarge
    )
    Text(
        text = "Account: ${data.account}",
        style = MaterialTheme.typography.bodyLarge
    )
    Text(
        text = "Holder: ${data.holderName}",
        style = MaterialTheme.typography.bodyLarge
    )
}

@Composable
internal fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Error",
        style = MaterialTheme.typography.headlineMedium,
        color = ErrorRed
    )
    Spacer(modifier = modifier.height(16.dp))
    Text(
        text = message,
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(modifier = modifier.height(24.dp))
    Button(onClick = onRetry) {
        Text("Retry")
    }
}

@Preview(showBackground = true)
@Composable
private fun SenderContentIdleEmptyPreview() {
    Tap2TransferTheme {
        SenderContent(
            uiState = NfcState.Idle,
            amount = "",
            countdown = 50L,
            onAmountChange = {},
            onStartTransfer = {},
            onRetry = {},
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SenderContentIdleWithAmountPreview() {
    Tap2TransferTheme {
        SenderContent(
            uiState = NfcState.Idle,
            amount = "50.00",
            countdown = 50L,
            onAmountChange = {},
            onStartTransfer = {},
            onRetry = {},
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SenderContentConnectingPreview() {
    Tap2TransferTheme {
        SenderContent(
            uiState = NfcState.Connecting,
            amount = "50.00",
            countdown = 50L,
            onAmountChange = {},
            onStartTransfer = {},
            onRetry = {},
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SenderContentWaitingPreview() {
    Tap2TransferTheme {
        SenderContent(
            uiState = NfcState.WaitingConfirmation,
            amount = "50.00",
            countdown = 35L,
            onAmountChange = {},
            onStartTransfer = {},
            onRetry = {},
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SenderContentSuccessPreview() {
    Tap2TransferTheme {
        SenderContent(
            uiState = NfcState.Success(
                data = AccountData("0001", "12345-6", "John Doe")
            ),
            amount = "50.00",
            countdown = 0L,
            onAmountChange = {},
            onStartTransfer = {},
            onRetry = {},
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SenderContentErrorPreview() {
    Tap2TransferTheme {
        SenderContent(
            uiState = NfcState.Error("Connection timeout"),
            amount = "50.00",
            countdown = 0L,
            onAmountChange = {},
            onStartTransfer = {},
            onRetry = {},
            onNavigateBack = {}
        )
    }
}
