package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun ShapeRenderer(
    shapeKey: String,
    color: Color,
    alpha: Float,
    scale: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2
        val cy = h / 2

        when (shapeKey) {
            "CROSS" -> {
                // Draw a beautiful elegant Christian Cross
                val crossWidth = (w * 0.15f) * scale
                val crossHeight = (h * 0.8f) * scale
                val horizontalWidth = (w * 0.55f) * scale
                val horizontalHeight = (h * 0.14f) * scale

                // Vertical beam
                drawRoundRect(
                    color = color,
                    topLeft = Offset(cx - crossWidth / 2, cy - crossHeight / 2),
                    size = Size(crossWidth, crossHeight),
                    cornerRadius = CornerRadius(crossWidth * 0.2f, crossWidth * 0.2f),
                    alpha = alpha
                )

                // Horizontal beam positioned at ~1/3 from top
                val horizY = cy - crossHeight / 2 + crossHeight * 0.22f
                drawRoundRect(
                    color = color,
                    topLeft = Offset(cx - horizontalWidth / 2, horizY),
                    size = Size(horizontalWidth, horizontalHeight),
                    cornerRadius = CornerRadius(horizontalHeight * 0.2f, horizontalHeight * 0.2f),
                    alpha = alpha
                )
            }
            "STAR" -> {
                // Star of Bethlehem: 4 primary pointed rays with soft glow
                val path = Path().apply {
                    // Vertical long ray
                    val rY = (h * 0.5f) * scale
                    val rX = (w * 0.12f) * scale

                    moveTo(cx, cy - rY)
                    quadraticTo(cx + rX * 0.2f, cy - rX * 0.2f, cx + rX, cy)
                    quadraticTo(cx + rX * 0.2f, cy + rX * 0.2f, cx, cy + rY)
                    quadraticTo(cx - rX * 0.2f, cy + rX * 0.2f, cx - rX, cy)
                    quadraticTo(cx - rX * 0.2f, cy - rX * 0.2f, cx, cy - rY)

                    // Horizontal short ray
                    val rxH = (w * 0.35f) * scale
                    val ryH = (h * 0.08f) * scale
                    moveTo(cx - rxH, cy)
                    quadraticTo(cx - ryH * 0.2f, cy - ryH * 0.2f, cx, cy - ryH)
                    quadraticTo(cx + ryH * 0.2f, cy - ryH * 0.2f, cx + rxH, cy)
                    quadraticTo(cx + ryH * 0.2f, cy + ryH * 0.2f, cx, cy + ryH)
                    quadraticTo(cx - ryH * 0.2f, cy + ryH * 0.2f, cx - rxH, cy)
                }
                drawPath(path = path, color = color, alpha = alpha)
            }
            "BIBLE" -> {
                // Open holy scripture pages
                val path = Path().apply {
                    val bw = (w * 0.6f) * scale
                    val bh = (h * 0.45f) * scale

                    // Left Page
                    moveTo(cx, cy + bh * 0.4f)
                    cubicTo(cx - bw * 0.25f, cy + bh * 0.6f, cx - bw * 0.45f, cy + bh * 0.3f, cx - bw * 0.5f, cy + bh * 0.4f)
                    lineTo(cx - bw * 0.5f, cy - bh * 0.4f)
                    cubicTo(cx - bw * 0.45f, cy - bh * 0.5f, cx - bw * 0.25f, cy - bh * 0.2f, cx, cy - bh * 0.4f)
                    close()

                    // Right Page
                    moveTo(cx, cy + bh * 0.4f)
                    cubicTo(cx + bw * 0.25f, cy + bh * 0.6f, cx + bw * 0.45f, cy + bh * 0.3f, cx + bw * 0.5f, cy + bh * 0.4f)
                    lineTo(cx + bw * 0.5f, cy - bh * 0.4f)
                    cubicTo(cx + bw * 0.45f, cy - bh * 0.5f, cx + bw * 0.25f, cy - bh * 0.2f, cx, cy - bh * 0.4f)
                    close()
                }
                drawPath(path = path, color = color, alpha = alpha)

                // Draw central ribbon bookmark
                val ribbonWidth = (w * 0.04f) * scale
                val ribbonHeight = (h * 0.52f) * scale
                drawRoundRect(
                    color = color,
                    topLeft = Offset(cx - ribbonWidth / 2, cy - ribbonHeight * 0.75f),
                    size = Size(ribbonWidth, ribbonHeight),
                    cornerRadius = CornerRadius(ribbonWidth * 0.2f, ribbonWidth * 0.2f),
                    alpha = alpha * 0.8f
                )
            }
            "BORDER_ELEGANT" -> {
                // Sophisticated double-line invitation frame border
                val padding = (w * 0.04f) * scale
                val strokeWidth = (w * 0.008f) * scale

                // Outer rect
                drawRect(
                    color = color,
                    topLeft = Offset(padding, padding),
                    size = Size(w - padding * 2, h - padding * 2),
                    style = Stroke(width = strokeWidth),
                    alpha = alpha
                )

                // Inner rect
                val innerPadding = padding + (w * 0.02f) * scale
                drawRect(
                    color = color,
                    topLeft = Offset(innerPadding, innerPadding),
                    size = Size(w - innerPadding * 2, h - innerPadding * 2),
                    style = Stroke(width = strokeWidth * 0.5f),
                    alpha = alpha * 0.7f
                )

                // Decorative corner accents
                val cornerLength = (w * 0.06f) * scale
                // Top-Left corner block
                drawRect(
                    color = color,
                    topLeft = Offset(padding - strokeWidth * 0.5f, padding - strokeWidth * 0.5f),
                    size = Size(cornerLength, cornerLength),
                    alpha = alpha
                )
                // Top-Right corner block
                drawRect(
                    color = color,
                    topLeft = Offset(w - padding - cornerLength + strokeWidth * 0.5f, padding - strokeWidth * 0.5f),
                    size = Size(cornerLength, cornerLength),
                    alpha = alpha
                )
                // Bottom-Left corner block
                drawRect(
                    color = color,
                    topLeft = Offset(padding - strokeWidth * 0.5f, h - padding - cornerLength + strokeWidth * 0.5f),
                    size = Size(cornerLength, cornerLength),
                    alpha = alpha
                )
                // Bottom-Right corner block
                drawRect(
                    color = color,
                    topLeft = Offset(w - padding - cornerLength + strokeWidth * 0.5f, h - padding - cornerLength + strokeWidth * 0.5f),
                    size = Size(cornerLength, cornerLength),
                    alpha = alpha
                )
            }
        }
    }
}
