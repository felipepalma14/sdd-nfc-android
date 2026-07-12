package com.felipepalma14.tap2transfer.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.felipepalma14.tap2transfer.ui.theme.Tap2TransferTheme

@Composable
fun PulsingAnimation(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF6650A4),
    minScale: Float = 0.8f,
    maxScale: Float = 1.2f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulsing")
    val scale by infiniteTransition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Canvas(
        modifier = modifier.size(120.dp)
    ) {
        val radius = (size.minDimension / 2f) * scale
        drawCircle(
            color = color,
            radius = radius,
            style = Fill
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PulsingAnimationPreview() {
    Tap2TransferTheme {
        PulsingAnimation()
    }
}
