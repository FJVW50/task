package com.example.mynative.ko.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.Shader
import android.os.Build
import androidx.annotation.FloatRange
import com.example.mynative.ko.MainActivity

/**
 * 模糊效果助手类
 * 根据设备 API 版本自动选择最佳模糊实现
 * 
 * 重要变更：已移除 RenderScript 支持
 * - API 31+ 使用 RenderEffect（硬件加速）
 * - API 30 及以下全部使用 C++ 模糊（Native）
 */
object BlurHelper {
    
    /**
     * 应用模糊到 Bitmap
     * @param bitmap 目标 Bitmap
     * @param radius 模糊半径 (1-100)
     * @param context Context
     * @return 模糊后的 Bitmap（新对象）
     */
    fun blurBitmap(bitmap: Bitmap, radius: Int, context: Context): Bitmap {
        val safeRadius = radius.coerceIn(1, 100)
        
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                // API 31+ 使用 RenderEffect（硬件加速）
                blurWithRenderEffect(bitmap, safeRadius)
            }
            else -> {
                // API 30 及以下使用 C++ 模糊
                blurWithNative(bitmap, safeRadius)
            }
        }
    }
    
    /**
     * 使用 RenderEffect 进行模糊（API 31+）
     * 硬件加速，性能最佳
     */
    @Suppress("NewApi")
    private fun blurWithRenderEffect(bitmap: Bitmap, radius: Int): Bitmap {
        val renderNode = RenderNode("blur")
        renderNode.setPosition(0, 0, bitmap.width, bitmap.height)
        
        val canvas = renderNode.beginRecording()
        canvas.drawBitmap(bitmap, 0f, 0f, null)
        renderNode.endRecording()
        
        val blurEffect = RenderEffect.createBlurEffect(
            radius.toFloat(),
            radius.toFloat(),
            Shader.TileMode.CLAMP
        )
        
        renderNode.setRenderEffect(blurEffect)
        
        val outputBitmap = Bitmap.createBitmap(
            bitmap.width,
            bitmap.height,
            Bitmap.Config.ARGB_8888
        )
        
        val outputCanvas = android.graphics.Canvas(outputBitmap)
        outputCanvas.drawRenderNode(renderNode)
        
        return outputBitmap
    }
    
    /**
     * 使用 C++ 模糊（API 30 及以下）
     * 纯软件实现，兼容性最好
     */
    private fun blurWithNative(bitmap: Bitmap, radius: Int): Bitmap {
        // 创建可复制的 Bitmap
        val outputBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        
        // 调用 C++ 模糊函数
        MainActivity().applyBlur(outputBitmap, radius)
        
        return outputBitmap
    }
    
    /**
     * 检查设备是否支持硬件加速模糊
     */
    fun supportsHardwareBlur(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }
    
    /**
     * 获取推荐的模糊半径
     * 根据设备性能调整
     */
    fun getRecommendedRadius(defaultRadius: Int): Int {
        return when {
            supportsHardwareBlur() -> defaultRadius // 高性能设备
            else -> (defaultRadius * 0.8f).toInt() // 中低性能设备
        }.coerceAtLeast(1)
    }
    
    /**
     * 获取当前使用的模糊技术名称
     */
    fun getBlurTechName(): String {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> "硬件加速 (RenderEffect)"
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> "硬件加速模糊 (API 31+)"
            else -> "C++ Native模糊"
        }
    }
}
