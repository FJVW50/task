package com.kyant.backdrop.effects

import android.graphics.RenderEffect
import android.os.Build
import androidx.annotation.FloatRange
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.GammaAdjustmentShaderString

/**
 * 创建 vibrancy 效果，使背景看起来更加生动和有光泽
 * 这种效果通过调整亮度和对比度来实现类似毛玻璃的视觉效果
 */
fun BackdropEffectScope.vibrancy(
    @FloatRange(from = 0.0, to = 1.0) intensity: Float = 1.0f
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    if (intensity <= 0f) return

    val shader = obtainRuntimeShader(
        "Vibrancy",
        GammaAdjustmentShaderString
    )
    shader.apply {
        setFloatUniform("power", 1.0f + intensity * 0.2f)
    }
    effect(RenderEffect.createRuntimeShaderEffect(shader, "content"))
}