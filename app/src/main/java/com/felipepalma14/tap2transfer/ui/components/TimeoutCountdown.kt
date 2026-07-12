package com.felipepalma14.tap2transfer.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.felipepalma14.tap2transfer.ui.theme.ErrorRed
import com.felipepalma14.tap2transfer.ui.theme.Tap2TransferTheme

@Composable
fun TimeoutCountdown(
    countdown: Long,
    modifier: Modifier = Modifier
) {
    val isWarning = countdown < 10 && countdown > 0
    val color = if (isWarning) ErrorRed else MaterialTheme.colorScheme.onSurface

    Text(
        text = "${countdown}s",
        style = MaterialTheme.typography.headlineLarge,
        color = color,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun TimeoutCountdownPreview() {
    Tap2TransferTheme {
        TimeoutCountdown(countdown = 35L)
    }
}

@Preview(showBackground = true)
@Composable
private fun TimeoutCountdownWarningPreview() {
    Tap2TransferTheme {
        TimeoutCountdown(countdown = 5L)
    }
}
