package com.felipepalma14.tap2transfer.ui.screens.confirmation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.felipepalma14.tap2transfer.ui.theme.Tap2TransferTheme
import java.util.Locale

@Composable
internal fun ConfirmationContent(
    uiState: ConfirmationUiState,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Transfer Confirmation",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = modifier.height(32.dp))

        Text(
            text = "Amount",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = String.format(Locale.US, "R$ %.2f", uiState.amount),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = modifier.height(24.dp))

        Text(
            text = "Agency: ${uiState.agency}",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "Account: ${uiState.account}",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "Holder: ${uiState.holderName}",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = modifier.height(48.dp))

        Button(
            onClick = onConfirm,
            modifier = modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "CONFIRM",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = modifier.height(16.dp))

        OutlinedButton(
            onClick = onCancel,
            modifier = modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text(
                text = "CANCEL",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ConfirmationContentPreview() {
    Tap2TransferTheme {
        ConfirmationContent(
            uiState = ConfirmationUiState(
                amount = 50.00,
                agency = "0001",
                account = "12345-6",
                holderName = "John Doe",
                sessionId = "preview-session"
            ),
            onConfirm = {},
            onCancel = {}
        )
    }
}
