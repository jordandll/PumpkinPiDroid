package com.example.pumpkinpiremote

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.pumpkinpiremote.ui.theme.LedGreen
import com.example.pumpkinpiremote.ui.theme.LedRed

private const val BOARD_ASPECT = 540f / 570f

@Composable
fun PumpkinBoard(
    litIds: Set<String>,
    onLedTapped: (Led) -> Unit,
    modifier: Modifier = Modifier,
) {
    val painter = painterResource(R.drawable.pumpkinpi_board)
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val maxW = constraints.maxWidth.toFloat()
        val maxH = constraints.maxHeight.toFloat()
        val fittedW = if ((maxW / maxH) > BOARD_ASPECT) maxH * BOARD_ASPECT else maxW
        val fittedH = fittedW / BOARD_ASPECT
        val density = LocalDensity.current
        val widthDp = with(density) { fittedW.toDp() }
        val heightDp = with(density) { fittedH.toDp() }

        Box(
            modifier = Modifier
                .size(widthDp, heightDp)
                .pointerInput(fittedW, fittedH) {
                    detectTapGestures { offset ->
                        val nx = offset.x / fittedW
                        val ny = offset.y / fittedH
                        PumpkinLeds.hitTest(nx, ny)?.let(onLedTapped)
                    }
                },
        ) {
            Image(
                painter = painter,
                contentDescription = stringResource(R.string.board_content_description),
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.width * PumpkinLeds.HIT_RADIUS
                for (led in PumpkinLeds.all) {
                    val center = Offset(led.nx * size.width, led.ny * size.height)
                    val color = if (led.kind == LedKind.Green) LedGreen else LedRed
                    val isLit = led.id in litIds
                    if (isLit) {
                        drawCircle(
                            color = color.copy(alpha = 0.55f),
                            radius = radius * 1.15f,
                            center = center,
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = radius * 0.35f,
                            center = center,
                        )
                    } else {
                        drawCircle(
                            color = color.copy(alpha = 0.35f),
                            radius = radius,
                            center = center,
                            style = Stroke(width = radius * 0.18f),
                        )
                    }
                }
            }
        }
    }
}
