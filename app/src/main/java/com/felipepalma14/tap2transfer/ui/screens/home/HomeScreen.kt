package com.felipepalma14.tap2transfer.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.felipepalma14.tap2transfer.ui.theme.Tap2TransferTheme

@Composable
fun HomeScreen(
    onNavigateToSettings: () -> Unit,
    onNavigateToSender: () -> Unit,
    onNavigateToReceiver: () -> Unit
) {
    HomeContent(
        onNavigateToSettings = onNavigateToSettings,
        onNavigateToSender = onNavigateToSender,
        onNavigateToReceiver = onNavigateToReceiver
    )
}

@Composable
internal fun HomeContent(
    onNavigateToSettings: () -> Unit,
    onNavigateToSender: () -> Unit,
    onNavigateToReceiver: () -> Unit,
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
            text = "Tap2Transfer",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = modifier.height(48.dp))

        Button(
            onClick = onNavigateToSender,
            modifier = modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "Sender Mode",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = modifier.height(16.dp))

        OutlinedButton(
            onClick = onNavigateToReceiver,
            modifier = modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "Receiver Mode",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = modifier.height(32.dp))

        TextButton(
            onClick = onNavigateToSettings
        ) {
            Text("Settings")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    Tap2TransferTheme {
        HomeContent(
            onNavigateToSettings = {},
            onNavigateToSender = {},
            onNavigateToReceiver = {}
        )
    }
}
