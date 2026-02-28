package com.example.clockapp.component

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clockapp.R
import com.example.clockapp.model.TimerState
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.shapes.Capsule

/**
 * 时间格式化函数
 */
fun formatTime(millis: Long): String {
    val hours = millis / 3600000
    val minutes = (millis % 3600000) / 60000
    val seconds = (millis % 60000) / 1000
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}

/**
 * 时间设置滑块组件 - 使用新的 LiquidSlider
 */
@Composable
fun TimeSlider(
    backdrop: Backdrop,
    initialTimeMs: Long,
    modifier: Modifier = Modifier,
    onTimeChange: (Int, Int, Int) -> Unit
) {
    var hours by remember { mutableStateOf((initialTimeMs / 3600000).toInt()) }
    var minutes by remember { mutableStateOf(((initialTimeMs % 3600000) / 60000).toInt()) }
    var seconds by remember { mutableStateOf(((initialTimeMs % 60000) / 1000).toInt()) }

    LaunchedEffect(hours, minutes, seconds) {
        onTimeChange(hours, minutes, seconds)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 小时滑块
        SliderRow(
            label = "小时",
            value = hours,
            onValueChange = { hours = it },
            backdrop = backdrop,
            max = 23
        )

        // 分钟滑块
        SliderRow(
            label = "分钟",
            value = minutes,
            onValueChange = { minutes = it },
            backdrop = backdrop,
            max = 59
        )

        // 秒滑块
        SliderRow(
            label = "秒",
            value = seconds,
            onValueChange = { seconds = it },
            backdrop = backdrop,
            max = 59
        )
    }
}

/**
 * 单个滑块行组件 - 使用 LiquidSlider
 */
@Composable
fun SliderRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    backdrop: Backdrop,
    max: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_sm))
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = colorResource(id = R.color.text_secondary),
            modifier = Modifier.width(40.dp)
        )

        LiquidSlider(
                            value = { value.toFloat() },
                            onValueChange = { onValueChange(it.toInt()) },
                            valueRange = 0f..max.toFloat(),
                            visibilityThreshold = 0.001f,
                            backdrop = backdrop,
                            modifier = Modifier.weight(1f),
                            contentDescription = "调整$label：$value"
                        )
        Text(
            text = value.toString().padStart(2, '0'),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(id = R.color.text_primary),
            modifier = Modifier.width(32.dp),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * 倒计时卡片组件
 * 支持多实例，每个卡片独立运行
 */
@Composable
fun TimerCard(
    timer: TimerState,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    onNameChange: (String) -> Unit = {},
    onTimeChange: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onToggle: () -> Unit = {},
    onReset: () -> Unit = {},
    onDelete: () -> Unit = {},
    onRingtoneSelect: () -> Unit = {},
    onRingtoneToggle: () -> Unit = {}
) {
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        backdrop = backdrop
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(id = R.dimen.card_padding_md)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_lg))
        ) {
            // 顶部：名称和删除按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 可编辑的名称
                var isEditingName by remember { mutableStateOf(false) }
                var nameText by remember { mutableStateOf(timer.name) }

                if (isEditingName) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                colorResource(id = R.color.glass_background),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp, 4.dp),
                        textStyle = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                            color = colorResource(id = R.color.text_primary),
                            fontWeight = FontWeight.Bold
                        ),
                        singleLine = true
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.spacing_sm)))
                    LiquidButton(
                        onClick = {
                            onNameChange(nameText)
                            isEditingName = false
                        },
                        backdrop = backdrop,
                        modifier = Modifier.height(dimensionResource(id = R.dimen.button_min_touch_size)),
                        tint = colorResource(id = R.color.accent_primary),
                        contentDescription = "确定修改名称"
                    ) {
                        Text(
                            text = "确定",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorResource(id = R.color.text_primary)
                        )
                    }
                } else {
                    Text(
                        text = timer.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(id = R.color.text_primary),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { isEditingName = true }
                    )
                }

                // 删除按钮
                LiquidButton(
                    onClick = onDelete,
                    backdrop = backdrop,
                    modifier = Modifier.size(dimensionResource(id = R.dimen.delete_button_size)),
                    tint = colorResource(id = R.color.error),
                    contentDescription = "删除倒计时${timer.name}"
                ) {
                    Text(
                        text = "×",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(id = R.color.text_primary)
                    )
                }
            }

            // 时间显示
            Text(
                text = formatTime(timer.remainingTimeMs),
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = if (timer.isRunning) colorResource(id = R.color.accent_secondary) else colorResource(id = R.color.text_primary),
                textAlign = TextAlign.Center
            )

            // 时间设置滑块
            if (!timer.isRunning) {
                TimeSlider(
                    backdrop = backdrop,
                    initialTimeMs = timer.initialTargetTimeMs,
                    onTimeChange = onTimeChange
                )
            }

            // 控制按钮行
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_md))
            ) {
                // 开始/暂停按钮
                LiquidButton(
                    onClick = onToggle,
                    backdrop = backdrop,
                    modifier = Modifier.weight(1f),
                    tint = if (timer.isRunning) colorResource(id = R.color.warning) else colorResource(id = R.color.accent_primary),
                    contentDescription = if (timer.isRunning) "暂停${timer.name}" else "开始${timer.name}"
                ) {
                    Text(
                        text = if (timer.isRunning) "暂停" else "开始",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorResource(id = R.color.text_primary)
                    )
                }

                // 重置按钮
                LiquidButton(
                    onClick = onReset,
                    backdrop = backdrop,
                    modifier = Modifier.weight(1f),
                    tint = colorResource(id = R.color.error),
                    contentDescription = "重置${timer.name}"
                ) {
                    Text(
                        text = "重置",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorResource(id = R.color.text_primary)
                    )
                }
            }

            // 铃声设置行
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 铃声选择按钮
                LiquidButton(
                    onClick = onRingtoneSelect,
                    backdrop = backdrop,
                    modifier = Modifier.weight(1f),
                    tint = colorResource(id = R.color.success),
                    contentDescription = if (timer.ringtoneUri != null) "更改${timer.name}的铃声" else "为${timer.name}选择铃声"
                ) {
                    Text(
                        text = if (timer.ringtoneUri != null) "已选铃声" else "选择铃声",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorResource(id = R.color.text_primary)
                    )
                }

                // 铃声开关
                Row(
                    modifier = Modifier.padding(start = dimensionResource(id = R.dimen.spacing_sm)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "铃声",
                        fontSize = 14.sp,
                        color = colorResource(id = R.color.text_secondary),
                        modifier = Modifier.padding(end = dimensionResource(id = R.dimen.spacing_sm))
                    )
                    LiquidToggle(
                        selected = { timer.isRingtoneEnabled },
                        onSelect = { onRingtoneToggle() },
                        backdrop = backdrop,
                        contentDescription = if (timer.isRingtoneEnabled) "关闭${timer.name}的铃声" else "开启${timer.name}的铃声"
                    )
                }
            }
        }
    }
}