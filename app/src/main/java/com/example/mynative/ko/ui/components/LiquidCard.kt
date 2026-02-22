package com.example.mynative.ko.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight

/**
 * 液态玻璃卡片
 *
 * 功能特性：
 * - 增强版液态玻璃效果
 * - 支持点击交互
 * - 可自定义圆角和内边距
 * - 优雅的视觉反馈
 *
 * @param backdrop 背景效果
 * @param modifier 修饰符
 * @param onClick 点击回调（可选）
 * @param cornerRadius 圆角大小
 * @param contentPadding 内容内边距
 * @param surfaceColor 表面颜色
 * @param content 卡片内容
 */
@Composable
fun LiquidCard(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    cornerRadius: Dp = 16.dp,
    contentPadding: Dp = 16.dp,
    surfaceColor: Color = Color.White.copy(alpha = 0.1f),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(cornerRadius) },
                effects = {
                    vibrancy()
                    blur(3f.dp.toPx())
                    lens(8f.dp.toPx(), 16f.dp.toPx())
                },
                highlight = { Highlight.Plain },
                onDrawSurface = {
                    drawRect(surfaceColor)
                }
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(contentPadding)
    ) {
        content()
    }
}
