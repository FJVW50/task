package com.example.clockapp.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clockapp.R
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

/**
 * 时钟卡片组件
 * 包含模拟时钟和数字时钟
 */
@Composable
fun ClockCard(
    backdrop: Backdrop,
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableStateOf(getCurrentTimeString()) }

    // 每秒更新时间
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            currentTime = getCurrentTimeString()
        }
    }

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        backdrop = backdrop
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(id = R.dimen.card_padding_lg)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_lg))
        ) {
            Text(
                text = "当前时间",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = colorResource(id = R.color.text_secondary),
                modifier = Modifier.semantics {
                    this.contentDescription = "时钟标题"
                }
            )

            // 模拟时钟
            AnalogClock(
                modifier = Modifier.size(dimensionResource(id = R.dimen.analog_clock_size))
            )

            // 数字时钟
            Text(
                text = currentTime,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = colorResource(id = R.color.accent_primary),
                textAlign = TextAlign.Center,
                letterSpacing = 2.sp,
                modifier = Modifier.semantics {
                    this.contentDescription = "当前数字时间：$currentTime"
                }
            )
        }
    }
}

/**
 * 模拟时钟组件
 */
@Composable
fun AnalogClock(
    modifier: Modifier = Modifier
) {
    var time by remember { mutableStateOf(Calendar.getInstance()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            time = Calendar.getInstance()
        }
    }

    val hours = time.get(Calendar.HOUR)
    val minutes = time.get(Calendar.MINUTE)
    val seconds = time.get(Calendar.SECOND)

    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val centerX = canvasWidth / 2f
        val centerY = canvasHeight / 2f
        val radius = (minOf(canvasWidth, canvasHeight) / 2f) - 8.dp.toPx()

        // 绘制表盘背景
        drawCircle(
            color = colorResource(id = R.color.glass_background),
            radius = radius,
            center = Offset(centerX, centerY)
        )

        // 绘制表盘边框
        drawCircle(
            color = colorResource(id = R.color.accent_tertiary).copy(alpha = 0.6f),
            radius = radius,
            center = Offset(centerX, centerY),
            style = Stroke(width = 2.dp.toPx())
        )

        // 绘制刻度
        for (i in 0 until 60) {
            val angle = Math.toRadians((i * 6).toDouble())
            val isHourMark = i % 5 == 0

            val startRadius = radius - (if (isHourMark) 12.dp.toPx() else 6.dp.toPx())
            val endRadius = radius - 2.dp.toPx()

            val startX = centerX + (startRadius * kotlin.math.cos(angle - Math.PI / 2)).toFloat()
            val startY = centerY + (startRadius * kotlin.math.sin(angle - Math.PI / 2)).toFloat()
            val endX = centerX + (endRadius * kotlin.math.cos(angle - Math.PI / 2)).toFloat()
            val endY = centerY + (endRadius * kotlin.math.sin(angle - Math.PI / 2)).toFloat()

            drawLine(
                color = if (isHourMark) colorResource(id = R.color.text_primary).copy(alpha = 0.9f) else colorResource(id = R.color.text_primary).copy(alpha = 0.4f),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = if (isHourMark) 2.dp.toPx() else 1.dp.toPx()
            )
        }

        // 绘制数字
        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = 14.dp.toPx()
            alpha = 230
        }

        for (i in 1..12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val numberRadius = radius - 28.dp.toPx()
            val x = centerX + (numberRadius * kotlin.math.cos(angle)).toFloat()
            val y = centerY + (numberRadius * kotlin.math.sin(angle)).toFloat() + 5.dp.toPx()

            drawContext.canvas.nativeCanvas.drawText(
                i.toString(),
                x,
                y,
                textPaint
            )
        }

        // 绘制时针
        val hourAngle = Math.toRadians(((hours % 12) * 30 + minutes * 0.5 - 90).toDouble())
        val hourLength = radius * 0.5f
        val hourX = centerX + (hourLength * kotlin.math.cos(hourAngle)).toFloat()
        val hourY = centerY + (hourLength * kotlin.math.sin(hourAngle)).toFloat()

        drawLine(
            color = colorResource(id = R.color.clock_hour),
            start = Offset(centerX, centerY),
            end = Offset(hourX, hourY),
            strokeWidth = 4.dp.toPx()
        )

        // 绘制分针
        val minuteAngle = Math.toRadians((minutes * 6 + seconds * 0.1 - 90).toDouble())
        val minuteLength = radius * 0.7f
        val minuteX = centerX + (minuteLength * kotlin.math.cos(minuteAngle)).toFloat()
        val minuteY = centerY + (minuteLength * kotlin.math.sin(minuteAngle)).toFloat()

        drawLine(
            color = colorResource(id = R.color.clock_minute),
            start = Offset(centerX, centerY),
            end = Offset(minuteX, minuteY),
            strokeWidth = 3.dp.toPx()
        )

        // 绘制秒针
        val secondAngle = Math.toRadians((seconds * 6 - 90).toDouble())
        val secondLength = radius * 0.85f
        val secondX = centerX + (secondLength * kotlin.math.cos(secondAngle)).toFloat()
        val secondY = centerY + (secondLength * kotlin.math.sin(secondAngle)).toFloat()

        drawLine(
            color = colorResource(id = R.color.clock_second),
            start = Offset(centerX, centerY),
            end = Offset(secondX, secondY),
            strokeWidth = 2.dp.toPx()
        )

        // 绘制中心点
        drawCircle(
            color = colorResource(id = R.color.text_tertiary),
            radius = 6.dp.toPx(),
            center = Offset(centerX, centerY)
        )
    }
}

/**
 * 液态玻璃卡片容器组件
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    backdrop: Backdrop,
    content: @Composable ColumnScope.() -> Unit
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(dimensionResource(id = R.dimen.card_corner_radius)) },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(
                        refractionHeight = 16.dp.toPx(),
                        refractionAmount = 32.dp.toPx(),
                        depthEffect = true
                    )
                }
            )
            .background(colorResource(id = R.color.glass_background)),
        content = content
    )
}

/**
 * 获取当前时间字符串
 */
private fun getCurrentTimeString(): String {
    val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return dateFormat.format(Date())
}