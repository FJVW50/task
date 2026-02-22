package com.example.mynative.ko.ui.components

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.util.*
import kotlin.math.*

enum class ClockShape {
    CIRCLE,
    SQUARE,
    ROUNDED_SQUARE,
    HEXAGON
}

@Composable
fun LiquidGlassClock(
    modifier: Modifier = Modifier,
    size: Dp = 280.dp,
    shape: ClockShape = ClockShape.CIRCLE,
    enhanced: Boolean = false,
    showSeconds: Boolean = true
) {
    val timeState = remember { mutableStateOf(Calendar.getInstance()) }
    
    LaunchedEffect(Unit) {
        while (true) {
            timeState.value = Calendar.getInstance()
            delay(1000)
        }
    }
    
    val density = LocalDensity.current
    val sizePx = with(density) { size.toPx() }
    val centerX = sizePx / 2f
    val centerY = sizePx / 2f
    val radius = (sizePx / 2f) * 0.88f
    
    Canvas(modifier = modifier.size(size)) {
        drawLiquidGlassClock(
            center = Offset(centerX, centerY),
            radius = radius,
            calendar = timeState.value,
            shape = shape,
            enhanced = enhanced,
            showSeconds = showSeconds
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLiquidGlassClock(
    center: Offset,
    radius: Float,
    calendar: Calendar,
    shape: ClockShape,
    enhanced: Boolean,
    showSeconds: Boolean
) {
    val hour = calendar.get(Calendar.HOUR) % 12
    val minute = calendar.get(Calendar.MINUTE)
    val second = calendar.get(Calendar.SECOND)
    val milliseconds = calendar.get(Calendar.MILLISECOND)
    val smoothSecond = second + milliseconds / 1000f
    
    // 创建形状路径
    val shapePath = createShapePath(center, radius, shape)
    
    clipPath(shapePath) {
        drawMultiLayerLiquidGlassBackground(center, radius, enhanced)
        if (enhanced) {
            drawLiquidParticles(center, radius)
        }
        drawAdvancedGlowRing(center, radius, enhanced)
        if (enhanced) {
            drawGlassShimmer(center, radius)
        }
        drawModernMarks(center, radius)
        drawModernHands(center, radius, hour, minute, smoothSecond, showSeconds, enhanced)
        drawCenterJewelWithBreathe(center, enhanced)
    }
    
    drawAdvancedShapeBorder(shapePath, shape)
    if (enhanced) {
        drawOuterLiquidGlow(center, radius)
    }
}

private fun createShapePath(
    center: Offset,
    radius: Float,
    shape: ClockShape
): Path {
    return Path().apply {
        when (shape) {
            ClockShape.CIRCLE -> {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        center.x - radius, center.y - radius,
                        center.x + radius, center.y + radius
                    )
                )
            }
            ClockShape.SQUARE -> {
                addRect(
                    androidx.compose.ui.geometry.Rect(
                        center.x - radius, center.y - radius,
                        center.x + radius, center.y + radius
                    )
                )
            }
            ClockShape.ROUNDED_SQUARE -> {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        center.x - radius, center.y - radius,
                        center.x + radius, center.y + radius,
                        radius * 0.2f, radius * 0.2f
                    )
                )
            }
            ClockShape.HEXAGON -> {
                val sides = 6
                val angleStep = (2 * PI / sides).toFloat()
                var startX = center.x + radius * cos(-PI.toFloat() / 2f)
                var startY = center.y + radius * sin(-PI.toFloat() / 2f)
                moveTo(startX, startY)
                for (i in 1 until sides) {
                    val angle = -PI.toFloat() / 2f + i * angleStep
                    val x = center.x + radius * cos(angle)
                    val y = center.y + radius * sin(angle)
                    lineTo(x, y)
                }
                close()
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMultiLayerLiquidGlassBackground(
    center: Offset,
    radius: Float,
    enhanced: Boolean
) {
    val nativeCanvas = drawContext.canvas.nativeCanvas
    val paint = Paint().apply {
        isAntiAlias = true
    }
    
    val baseAlpha = if (enhanced) 0.12f else 0.18f
    val blurFactor = if (enhanced) 0.8f else 1f
    
    paint.color = android.graphics.Color.parseColor("#15FFFFFF")
    paint.maskFilter = BlurMaskFilter(6f * blurFactor, BlurMaskFilter.Blur.NORMAL)
    nativeCanvas.drawCircle(center.x, center.y, radius * 0.95f, paint)
    
    paint.color = android.graphics.Color.parseColor("#25FFFFFF")
    paint.maskFilter = BlurMaskFilter(10f * blurFactor, BlurMaskFilter.Blur.NORMAL)
    nativeCanvas.drawCircle(center.x, center.y, radius * 0.92f, paint)
    
    paint.color = android.graphics.Color.parseColor("#${(0x35 * baseAlpha / 0.18f).toInt().toString(16).padStart(2, '0')}FFFFFF")
    paint.maskFilter = BlurMaskFilter(15f * blurFactor, BlurMaskFilter.Blur.OUTER)
    nativeCanvas.drawCircle(center.x, center.y, radius * 0.88f, paint)
    
    paint.maskFilter = null
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLiquidParticles(
    center: Offset,
    radius: Float
) {
    val time = System.currentTimeMillis() / 1000f
    val particleCount = 12
    
    for (i in 0 until particleCount) {
        val angle = (i * (2 * PI / particleCount) + time * 0.5f).toFloat()
        val distance = radius * 0.65f + sin(time + i) * radius * 0.15f
        val particleX = center.x + cos(angle) * distance
        val particleY = center.y + sin(angle) * distance
        val particleRadius = 4f + sin(time * 2 + i) * 2.5f
        val alpha = 0.15f + sin(time * 3 + i) * 0.1f
        
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = particleRadius,
            center = Offset(particleX, particleY)
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAdvancedGlowRing(
    center: Offset,
    radius: Float,
    enhanced: Boolean
) {
    val ringCount = if (enhanced) 3 else 2
    
    for (i in 0 until ringCount) {
        val ringRadius = radius + 4f + i * 2.5f
        drawCircle(
            color = Color.White.copy(alpha = 0.25f - i * 0.08f),
            radius = ringRadius,
            center = center,
            style = Stroke(width = 3.5f - i * 0.5f)
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGlassShimmer(
    center: Offset,
    radius: Float
) {
    val time = System.currentTimeMillis() / 1000f
    val shimmerIntensity = (sin(time * 2f) + 1f) * 0.5f
    
    drawCircle(
        color = Color.White.copy(alpha = shimmerIntensity * 0.35f),
        radius = radius * 0.65f,
        center = center
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawModernMarks(
    center: Offset,
    radius: Float
) {
    for (i in 0 until 12) {
        val angle = i * 30f - 90f
        val innerRadius = radius * 0.78f
        val outerRadius = radius * 0.88f
        
        rotate(angle, center) {
            drawLine(
                color = Color.White,
                start = Offset(center.x + innerRadius, center.y),
                end = Offset(center.x + outerRadius, center.y),
                strokeWidth = 5.5f
            )
            drawLine(
                color = Color(0xFFE0FFFF).copy(alpha = 0.7f),
                start = Offset(center.x + innerRadius, center.y),
                end = Offset(center.x + outerRadius, center.y),
                strokeWidth = 2.5f
            )
        }
    }
    
    for (i in 0 until 60) {
        if (i % 5 == 0) continue
        val angle = i * 6f - 90f
        val markRadius = radius * 0.93f
        
        rotate(angle, center) {
            drawCircle(
                color = Color.White.copy(alpha = 0.5f),
                radius = 2f,
                center = Offset(center.x + markRadius, center.y)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawModernHands(
    center: Offset,
    radius: Float,
    hour: Int,
    minute: Int,
    second: Float,
    showSeconds: Boolean,
    enhanced: Boolean
) {
    val hourAngle = hour * 30f + minute * 0.5f + second * 0.0083f - 90f
    val minuteAngle = minute * 6f + second * 0.1f - 90f
    val secondAngle = second * 6f - 90f
    
    drawHand(center, hourAngle, radius * 0.5f, 6.5f, Color.White)
    drawHand(center, minuteAngle, radius * 0.68f, 4.5f, Color.White)
    
    if (showSeconds) {
        val secondColor = if (enhanced) Color(0xFFFF6B6B) else Color.White.copy(alpha = 0.8f)
        drawHand(center, secondAngle, radius * 0.82f, 2f, secondColor)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHand(
    center: Offset,
    angle: Float,
    length: Float,
    width: Float,
    color: Color
) {
    rotate(angle, center) {
        drawLine(
            color = Color.Black.copy(alpha = 0.25f),
            start = Offset(center.x + 2.5f, center.y + 2.5f),
            end = Offset(center.x + length + 2.5f, center.y + 2.5f),
            strokeWidth = width + 1.5f,
            cap = StrokeCap.Round
        )
        
        drawLine(
            color = color,
            start = center,
            end = Offset(center.x + length, center.y),
            strokeWidth = width,
            cap = StrokeCap.Round
        )
        
        drawLine(
            color = Color.White.copy(alpha = 0.35f),
            start = center,
            end = Offset(center.x + length, center.y),
            strokeWidth = width * 0.5f,
            cap = StrokeCap.Round
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCenterJewelWithBreathe(
    center: Offset,
    enhanced: Boolean
) {
    val time = System.currentTimeMillis() / 1000f
    val breatheScale = 1f + sin(time * 0.1f) * 0.12f
    val baseRadius = if (enhanced) 14f else 12f
    
    drawCircle(
        color = Color.White.copy(alpha = 0.5f),
        radius = baseRadius * breatheScale * 1.25f,
        center = center
    )
    
    drawCircle(
        color = Color.White.copy(alpha = 0.7f),
        radius = baseRadius * breatheScale * 0.95f,
        center = center
    )
    
    drawCircle(
        color = Color.White.copy(alpha = 0.9f),
        radius = baseRadius * breatheScale * 0.65f,
        center = center
    )
    
    drawCircle(
        color = Color.White,
        radius = baseRadius * breatheScale * 0.35f,
        center = center
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAdvancedShapeBorder(
    path: Path,
    shape: ClockShape
) {
    drawPath(
        path = path,
        color = Color.White.copy(alpha = 0.4f),
        style = Stroke(width = 4.5f)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOuterLiquidGlow(
    center: Offset,
    radius: Float
) {
    val time = System.currentTimeMillis() / 1000f
    val shimmerIntensity = (sin(time * 2f) + 1f) * 0.5f
    
    for (i in 0 until 3) {
        val glowRadius = radius + 12f + i * 6f
        val alpha = (0.15f - i * 0.04f) * shimmerIntensity
        
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = glowRadius,
            center = center
        )
    }
}
