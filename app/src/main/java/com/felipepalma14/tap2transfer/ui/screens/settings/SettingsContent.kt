package com.felipepalma14.tap2transfer.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.felipepalma14.tap2transfer.ui.theme.Tap2TransferTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsContent(
    uiState: SettingsUiState,
    onSetSenderMode: (Boolean) -> Unit,
    onSetAmount: (Double) -> Unit,
    onSetAgency: (String) -> Unit,
    onSetAccount: (String) -> Unit,
    onSetHolderName: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mode toggle
            Column {
                Text(
                    text = "Mode",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = modifier.height(8.dp))
                androidx.compose.foundation.layout.Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (uiState.isSenderMode) "Sender" else "Receiver",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Switch(
                        checked = uiState.isSenderMode,
                        onCheckedChange = onSetSenderMode
                    )
                }
            }

            // Amount input
            OutlinedTextField(
                value = if (uiState.amount > 0) uiState.amount.toString() else "",
                onValueChange = { value ->
                    value.toDoubleOrNull()?.let { onSetAmount(it) }
                },
                label = { Text("Amount") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = modifier.fillMaxWidth()
            )

            // Agency input
            OutlinedTextField(
                value = uiState.agency,
                onValueChange = onSetAgency,
                label = { Text("Agency") },
                modifier = modifier.fillMaxWidth()
            )

            // Account input
            OutlinedTextField(
                value = uiState.account,
                onValueChange = onSetAccount,
                label = { Text("Account") },
                modifier = modifier.fillMaxWidth()
            )

            // Holder name input
            OutlinedTextField(
                value = uiState.holderName,
                onValueChange = onSetHolderName,
                label = { Text("Holder Name") },
                modifier = modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsContentPreview() {
    Tap2TransferTheme {
        SettingsContent(
            uiState = SettingsUiState(
                isSenderMode = true,
                amount = 50.00,
                agency = "0001",
                account = "12345-6",
                holderName = "John Doe"
            ),
            onSetSenderMode = {},
            onSetAmount = {},
            onSetAgency = {},
            onSetAccount = {},
            onSetHolderName = {},
            onNavigateBack = {}
        )
    }
}
