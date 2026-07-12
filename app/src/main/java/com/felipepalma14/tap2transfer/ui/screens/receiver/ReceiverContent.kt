package com.felipepalma14.tap2transfer.ui.screens.receiver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.felipepalma14.tap2transfer.ui.theme.ErrorRed
import com.felipepalma14.tap2transfer.ui.theme.Tap2TransferTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReceiverContent(
    uiState: ReceiverState,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Receiver") },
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
                is ReceiverState.Idle -> ReadyContent()
                is ReceiverState.Waiting -> WaitingReceiverContent()
                is ReceiverState.Error -> ErrorReceiverContent(message = uiState.message)
            }
        }
    }
}

@Composable
internal fun ReadyContent(modifier: Modifier = Modifier) {
    Text(
        text = "Ready to Receive",
        style = MaterialTheme.typography.headlineMedium
    )
    Spacer(modifier = modifier.height(16.dp))
    Text(
        text = "Waiting for NFC connection...",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
internal fun WaitingReceiverContent(modifier: Modifier = Modifier) {
    Text(
        text = "Processing Transfer...",
        style = MaterialTheme.typography.headlineMedium
    )
}

@Composable
internal fun ErrorReceiverContent(
    message: String,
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
}

@Preview(showBackground = true)
@Composable
private fun ReceiverContentPreview() {
    Tap2TransferTheme {
        ReceiverContent(
            uiState = ReceiverState.Idle,
            onNavigateBack = {}
        )
    }
}
