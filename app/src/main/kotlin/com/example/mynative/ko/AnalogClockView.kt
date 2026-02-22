package com.example.mynative.ko

import android.animation.Animator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import java.util.*
import kotlin.math.*

class AnalogClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    enum class Shape {
        CIRCLE, SQUARE, ROUNDED_SQUARE, HEXAGON
    }
    
    // 高级液态玻璃效果参数
    data class LiquidParticle(
        var x: Float,
        var y: Float,
        var radius: Float,
        var alpha: Float,
        var speedX: Float,
        var speedY: Float,
        var color: Int
    )
    
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = Handler(Looper.getMainLooper())
    
    // 多层模糊效果
    private val blurEffects = listOf(
        BlurMaskFilter(4f, BlurMaskFilter.Blur.NORMAL),
        BlurMaskFilter(8f, BlurMaskFilter.Blur.NORMAL),
        BlurMaskFilter(12f, BlurMaskFilter.Blur.OUTER)
    )
    
    private var widthSize = 0
    private var heightSize = 0
    private var radius = 0f
    private var centerX = 0f
    private var centerY = 0f
    
    private var currentShape = Shape.CIRCLE
    private var customTypeface: Typeface? = null
    private var secondRotation = 0f
    private var minuteRotation = 0f
    private var hourRotation = 0f
    
    // 液态粒子系统
    private val liquidParticles = mutableListOf<LiquidParticle>()
    private var time = 0f
    
    // 玻璃光泽效果
    private var shimmerAngle = 0f
    private var shimmerIntensity = 0f
    
    // 3D 效果参数
    private var rotationX = 0f
    private var rotationY = 0f
    private var targetRotationX = 0f
    private var targetRotationY = 0f
    
    // 呼吸效果
    private var breathePhase = 0f
    
    private val updateRunnable = object : Runnable {
        override fun run() {
            time += 0.016f
            updateParticles()
            updateShimmer()
            update3DRotation()
            updateBreatheEffect()
            invalidate()
            handler.postDelayed(this, 16) // 60fps
        }
    }
    
    init {
        initParticles()
        handler.post(updateRunnable)
    }
    
    private fun initParticles() {
        liquidParticles.clear()
        for (i in 0 until 20) {
            liquidParticles.add(
                LiquidParticle(
                    x = Random().nextFloat(),
                    y = Random().nextFloat(),
                    radius = Random().nextFloat() * 15 + 5,
                    alpha = Random().nextFloat() * 0.3f + 0.1f,
                    speedX = (Random().nextFloat() - 0.5f) * 0.002f,
                    speedY = (Random().nextFloat() - 0.5f) * 0.002f,
                    color = if (Random().nextBoolean()) Color.WHITE else Color.parseColor("#80E0FFFF")
                )
            )
        }
    }
    
    private fun updateParticles() {
        liquidParticles.forEach { particle ->
            particle.x += particle.speedX
            particle.y += particle.speedY
            
            // 边界检测和反弹
            if (particle.x < 0 || particle.x > 1) particle.speedX *= -1
            if (particle.y < 0 || particle.y > 1) particle.speedY *= -1
            
            // 动态大小变化
            particle.radius += sin(time * 2 + particle.x * 10) * 0.1f
            particle.radius = particle.radius.coerceIn(3f, 20f)
            
            // 动态透明度变化
            particle.alpha = 0.1f + sin(time * 3 + particle.y * 10) * 0.15f + 0.1f
        }
    }
    
    private fun updateShimmer() {
        shimmerAngle = (shimmerAngle + 1.5f) % 360
        shimmerIntensity = (sin(time * 2) + 1) * 0.5f
    }
    
    private fun update3DRotation() {
        rotationX += (targetRotationX - rotationX) * 0.1f
        rotationY += (targetRotationY - rotationY) * 0.1f
    }
    
    private fun updateBreatheEffect() {
        breathePhase += 0.02f
    }
    
    fun setShape(shape: Shape) {
        currentShape = shape
        invalidate()
    }
    
    fun setClockTypeface(typeface: Typeface?) {
        customTypeface = typeface
        invalidate()
    }
    
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        widthSize = w
        heightSize = h
        radius = (w.coerceAtMost(h)) / 2f * 0.8f
        centerX = w / 2f
        centerY = h / 2f
        initParticles()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val path = createShapePath()
        canvas.save()
        canvas.clipPath(path)
        
        // 多层液态玻璃背景
        drawMultiLayerLiquidBackground(canvas)
        
        // 液态粒子效果
        drawLiquidParticles(canvas)
        
        // 高级光晕环
        drawAdvancedGlowRing(canvas)
        
        // 玻璃光泽效果
        drawGlassShimmer(canvas)
        
        // 现代化刻度
        drawModernMarks(canvas)
        
        // 现代化指针
        drawModernHands(canvas)
        
        // 中心宝石（带呼吸效果）
        drawCenterJewelWithBreathe(canvas)
        
        canvas.restore()
        
        // 形状边框（带渐变）
        drawAdvancedShapeBorder(canvas, path)
        
        // 外部液态光晕
        drawOuterLiquidGlow(canvas)
    }
    
    private fun createShapePath(): Path {
        val path = Path()
        
        // 添加呼吸效果到半径
        val breatheScale = 1f + sin(breathePhase) * 0.02f
        val animatedRadius = radius * breatheScale
        
        when (currentShape) {
            Shape.CIRCLE -> {
                path.addCircle(centerX, centerY, animatedRadius, Path.Direction.CW)
            }
            Shape.SQUARE -> {
                path.addRect(
                    centerX - animatedRadius, centerY - animatedRadius,
                    centerX + animatedRadius, centerY + animatedRadius,
                    Path.Direction.CW
                )
            }
            Shape.ROUNDED_SQUARE -> {
                val rect = RectF(
                    centerX - animatedRadius, centerY - animatedRadius,
                    centerX + animatedRadius, centerY + animatedRadius
                )
                path.addRoundRect(rect, animatedRadius * 0.2f, animatedRadius * 0.2f, Path.Direction.CW)
            }
            Shape.HEXAGON -> {
                val sides = 6
                val angleStep = 2 * PI / sides
                path.moveTo(
                    (centerX + animatedRadius * cos(-PI / 2)).toFloat(),
                    (centerY + animatedRadius * sin(-PI / 2)).toFloat()
                )
                for (i in 1 until sides) {
                    val angle = -PI / 2 + i * angleStep
                    path.lineTo(
                        (centerX + animatedRadius * cos(angle)).toFloat(),
                        (centerY + animatedRadius * sin(angle)).toFloat()
                    )
                }
                path.close()
            }
        }
        
        return path
    }
    
    private fun drawMultiLayerLiquidBackground(canvas: Canvas) {
        // 第一层：深色液态背景
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#20FFFFFF")
        paint.maskFilter = blurEffects[0]
        canvas.drawCircle(centerX, centerY, radius * 0.95f, paint)
        
        // 第二层：中等模糊
        paint.color = Color.parseColor("#30FFFFFF")
        paint.maskFilter = blurEffects[1]
        canvas.drawCircle(centerX, centerY, radius * 0.92f, paint)
        
        // 第三层：轻度模糊 - 主要背景
        paint.color = Color.parseColor("#40FFFFFF")
        paint.maskFilter = blurEffects[2]
        canvas.drawCircle(centerX, centerY, radius * 0.88f, paint)
        
        paint.maskFilter = null
    }
    
    private fun drawLiquidParticles(canvas: Canvas) {
        liquidParticles.forEach { particle ->
            paint.style = Paint.Style.FILL
            paint.color = particle.color
            paint.alpha = (particle.alpha * 255).toInt()
            paint.maskFilter = blurEffects[1]
            
            val px = centerX + (particle.x - 0.5f) * radius * 1.6f
            val py = centerY + (particle.y - 0.5f) * radius * 1.6f
            
            canvas.drawCircle(px, py, particle.radius, paint)
        }
        
        paint.maskFilter = null
        paint.alpha = 255
    }
    
    private fun drawAdvancedGlowRing(canvas: Canvas) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        
        // 动态渐变光晕
        val colors = intArrayOf(
            Color.parseColor("#00FFFFFF"),
            Color.parseColor("#60FFFFFF"),
            Color.parseColor("#80E0FFFF"),
            Color.parseColor("#60FFFFFF"),
            Color.parseColor("#00FFFFFF")
        )
        val positions = floatArrayOf(0f, 0.25f, 0.5f, 0.75f, 1f)
        
        val rotationAngle = shimmerAngle * (PI / 180).toFloat()
        val shader = SweepGradient(
            centerX, centerY, 
            colors, 
            positions
        )
        paint.shader = shader
        
        // 多层光晕环
        for (i in 0 until 3) {
            val ringRadius = radius + 5 + i * 3
            canvas.drawCircle(centerX, centerY, ringRadius, paint)
        }
        
        paint.shader = null
    }
    
    private fun drawGlassShimmer(canvas: Canvas) {
        val shimmerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        shimmerPaint.style = Paint.Style.FILL
        
        // 创建流动的光泽效果
        val shimmerGradient = LinearGradient(
            centerX - radius, centerY - radius,
            centerX + radius, centerY + radius,
            intArrayOf(
                Color.parseColor("#00FFFFFF"),
                Color.parseColor("#40FFFFFF"),
                Color.parseColor("#00FFFFFF")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        
        shimmerPaint.shader = shimmerGradient
        shimmerPaint.alpha = (shimmerIntensity * 80).toInt()
        
        canvas.drawCircle(centerX, centerY, radius * 0.7f, shimmerPaint)
        
        shimmerPaint.shader = null
    }
    
    private fun drawModernMarks(canvas: Canvas) {
        // 主刻度（小时）
        for (i in 0..11) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val innerRadius = radius * 0.75f
            val outerRadius = radius * 0.88f
            
            val startX = (centerX + cos(angle) * innerRadius).toFloat()
            val startY = (centerY + sin(angle) * innerRadius).toFloat()
            val endX = (centerX + cos(angle) * outerRadius).toFloat()
            val endY = (centerY + sin(angle) * outerRadius).toFloat()
            
            // 渐变色刻度
            paint.color = Color.WHITE
            paint.strokeWidth = 6f
            paint.maskFilter = blurEffects[0]
            canvas.drawLine(startX, startY, endX, endY, paint)
            
            // 添加发光效果
            paint.color = Color.parseColor("#80E0FFFF")
            paint.strokeWidth = 3f
            canvas.drawLine(startX, startY, endX, endY, paint)
        }
        
        paint.maskFilter = null
        
        // 分钟刻度（更精细）
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#60FFFFFF")
        for (i in 0..59) {
            if (i % 5 == 0) continue
            val angle = Math.toRadians((i * 6 - 90).toDouble())
            val markRadius = radius * 0.95f
            val x = (centerX + cos(angle) * markRadius).toFloat()
            val y = (centerY + sin(angle) * markRadius).toFloat()
            canvas.drawCircle(x, y, 2.5f, paint)
        }
    }
    
    private fun drawModernHands(canvas: Canvas) {
        val calendar = Calendar.getInstance()
        val hours = calendar.get(Calendar.HOUR)
        val minutes = calendar.get(Calendar.MINUTE)
        val seconds = calendar.get(Calendar.SECOND)
        val milliseconds = calendar.get(Calendar.MILLISECOND)
        
        // 平滑秒针动画
        val smoothSeconds = seconds + milliseconds / 1000f
        secondRotation = smoothSeconds * 6f
        minuteRotation = minutes * 6f + smoothSeconds * 0.1f
        hourRotation = hours * 30f + minutes * 0.5f + smoothSeconds * 0.0083f
        
        // 带液态效果的指针
        drawLiquidHand(canvas, secondRotation, radius * 0.82f, 2.5f, Color.parseColor("#FF6B6B"), true)
        drawLiquidHand(canvas, minuteRotation, radius * 0.68f, 5f, Color.WHITE, true)
        drawLiquidHand(canvas, hourRotation, radius * 0.48f, 7f, Color.WHITE, true)
    }
    
    private fun drawLiquidHand(canvas: Canvas, angle: Float, length: Float, 
                               width: Float, color: Int, hasShadow: Boolean) {
        val radAngle = Math.toRadians((angle - 90).toDouble())
        val endX = (centerX + cos(radAngle) * length).toFloat()
        val endY = (centerY + sin(radAngle) * length).toFloat()
        
        // 阴影效果
        if (hasShadow) {
            paint.color = Color.parseColor("#40000000")
            paint.strokeWidth = width + 3
            paint.maskFilter = blurEffects[1]
            canvas.drawLine(centerX + 3, centerY + 3, endX + 3, endY + 3, paint)
            paint.maskFilter = null
        }
        
        // 主指针（带渐变效果）
        paint.strokeWidth = width
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = color
        paint.maskFilter = blurEffects[0]
        canvas.drawLine(centerX, centerY, endX, endY, paint)
        
        // 添加光泽层
        paint.color = Color.parseColor("#40FFFFFF")
        paint.strokeWidth = width * 0.6f
        canvas.drawLine(centerX, centerY, endX, endY, paint)
        
        paint.maskFilter = null
    }
    
    private fun drawCenterJewelWithBreathe(canvas: Canvas) {
        val breatheScale = 1f + sin(breathePhase) * 0.15f
        val baseRadius = 14f
        
        paint.style = Paint.Style.FILL
        
        // 外层光晕
        paint.color = Color.parseColor("#60FFFFFF")
        paint.maskFilter = blurEffects[2]
        canvas.drawCircle(centerX, centerY, baseRadius * breatheScale * 1.3f, paint)
        
        // 中层
        paint.color = Color.parseColor("#80FFFFFF")
        paint.maskFilter = blurEffects[1]
        canvas.drawCircle(centerX, centerY, baseRadius * breatheScale * 1.0f, paint)
        
        // 内层
        paint.color = Color.parseColor("#A0FFFFFF")
        paint.maskFilter = blurEffects[0]
        canvas.drawCircle(centerX, centerY, baseRadius * breatheScale * 0.7f, paint)
        
        // 核心
        paint.color = Color.WHITE
        paint.maskFilter = null
        canvas.drawCircle(centerX, centerY, baseRadius * breatheScale * 0.4f, paint)
    }
    
    private fun drawAdvancedShapeBorder(canvas: Canvas, path: Path) {
        // 渐变边框
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        
        val gradientColors = intArrayOf(
            Color.parseColor("#60FFFFFF"),
            Color.parseColor("#80E0FFFF"),
            Color.parseColor("#60FFFFFF")
        )
        
        val gradient = LinearGradient(
            centerX - radius, centerY - radius,
            centerX + radius, centerY + radius,
            gradientColors, null,
            Shader.TileMode.CLAMP
        )
        
        paint.shader = gradient
        paint.maskFilter = blurEffects[0]
        canvas.drawPath(path, paint)
        
        paint.shader = null
        paint.maskFilter = null
    }
    
    private fun drawOuterLiquidGlow(canvas: Canvas) {
        paint.style = Paint.Style.FILL
        
        // 外部液态光晕
        val glowColors = intArrayOf(
            Color.parseColor("#20FFFFFF"),
            Color.parseColor("#10FFFFFF"),
            Color.parseColor("#00FFFFFF")
        )
        
        for (i in 0 until 3) {
            val glowRadius = radius + 15 + i * 8
            val alpha = (0.2f - i * 0.05f) * shimmerIntensity
            
            paint.color = Color.argb((alpha * 255).toInt(), 255, 255, 255)
            paint.maskFilter = blurEffects[i.coerceAtMost(2)]
            canvas.drawCircle(centerX, centerY, glowRadius, paint)
        }
        
        paint.maskFilter = null
    }
    
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        handler.removeCallbacks(updateRunnable)
    }
}
