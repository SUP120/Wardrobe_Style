package com.fitscan.app.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Shared dot-grid backdrop used on all dark screens.
 * Call this as the first child inside a Box with fillMaxSize.
 */
@Composable
fun DotGridBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val spacing = 28.dp.toPx()
        val dotR    = 1.4.dp.toPx()
        val color   = Color.White.copy(alpha = 0.035f)
        var x = 0f
        while (x < size.width) {
            var y = 0f
            while (y < size.height) {
                drawCircle(color = color, radius = dotR, center = Offset(x, y))
                y += spacing
            }
            x += spacing
        }
    }
}
