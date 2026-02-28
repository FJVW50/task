package com.example.clockapp.widget

import android.content.Context
import android.graphics.*
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

class AnalogClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val clockPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var centerX = 0f
    private var centerY = 0f
    private var radius = 0f

    // Handler 用于管理重绘循环
    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            invalidate()
            handler.postDelayed(this, 1000)
        }
    }

    init {
        clockPaint.style = Paint.Style.STROKE
        clockPaint.strokeCap = Paint.Cap.ROUND
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = 40f
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // View 附加到窗口时开始重绘循环
        handler.post(updateRunnable)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        // View 从窗口分离时停止重绘循环，避免内存泄漏
        handler.removeCallbacks(updateRunnable)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        centerX = w / 2f
        centerY = h / 2f
        radius = (w / 2f) - 20f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 绘制表盘背景
        clockPaint.color = Color.parseColor("#FFFFFF")
        clockPaint.strokeWidth = 4f
        clockPaint.style = Paint.Style.FILL
        canvas.drawCircle(centerX, centerY, radius, clockPaint)

        // 绘制表盘边框
        clockPaint.style = Paint.Style.STROKE
        clockPaint.color = Color.parseColor("#81D4FA")
        clockPaint.strokeWidth = 4f
        canvas.drawCircle(centerX, centerY, radius, clockPaint)

        // 绘制刻度和数字
        drawFace(canvas)

        // 获取当前时间
        val now = System.currentTimeMillis()
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = now

        val hours = calendar.get(java.util.Calendar.HOUR_OF_DAY)
        val minutes = calendar.get(java.util.Calendar.MINUTE)
        val seconds = calendar.get(java.util.Calendar.SECOND)

        // 绘制指针
        drawHands(canvas, hours, minutes, seconds)

        // 绘制中心点
        clockPaint.color = Color.parseColor("#333333")
        clockPaint.style = Paint.Style.FILL
        canvas.drawCircle(centerX, centerY, 8f, clockPaint)
    }
    
    private fun drawFace(canvas: Canvas) {
        // 绘制刻度
        for (i in 0 until 60) {
            val angle = (i * 6).toFloat()
            val isHourMark = i % 5 == 0
            
            clockPaint.strokeWidth = if (isHourMark) 3f else 1f
            clockPaint.color = if (isHourMark) 
                Color.parseColor("#333333") else 
                Color.parseColor("#BDBDBD")
            
            val startRadius = radius - (if (isHourMark) 15f else 8f)
            val endRadius = radius - 3f
            
            val startAngle = Math.toRadians((angle - 90).toDouble())
            val endAngle = Math.toRadians((angle - 90).toDouble())
            
            val startX = centerX + (startRadius * cos(startAngle)).toFloat()
            val startY = centerY + (startRadius * sin(startAngle)).toFloat()
            val endX = centerX + (endRadius * cos(endAngle)).toFloat()
            val endY = centerY + (endRadius * sin(endAngle)).toFloat()
            
            canvas.drawLine(startX, startY, endX, endY, clockPaint)
        }
        
        // 绘制数字
        textPaint.color = Color.parseColor("#333333")
        textPaint.textSize = 32f
        for (i in 1..12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val numberRadius = radius - 40f
            val x = centerX + (numberRadius * cos(angle)).toFloat()
            val y = centerY + (numberRadius * sin(angle)).toFloat() + 12f
            canvas.drawText(i.toString(), x, y, textPaint)
        }
    }
    
    private fun drawHands(canvas: Canvas, hours: Int, minutes: Int, seconds: Int) {
        // 时针
        val hourAngle = Math.toRadians(((hours % 12) * 30 + minutes * 0.5 - 90).toDouble())
        val hourLength = radius * 0.5f
        val hourX = centerX + (hourLength * cos(hourAngle)).toFloat()
        val hourY = centerY + (hourLength * sin(hourAngle)).toFloat()
        
        clockPaint.color = Color.parseColor("#2196F3")
        clockPaint.strokeWidth = 6f
        canvas.drawLine(centerX, centerY, hourX, hourY, clockPaint)
        
        // 分针
        val minuteAngle = Math.toRadians((minutes * 6 + seconds * 0.1 - 90).toDouble())
        val minuteLength = radius * 0.7f
        val minuteX = centerX + (minuteLength * cos(minuteAngle)).toFloat()
        val minuteY = centerY + (minuteLength * sin(minuteAngle)).toFloat()
        
        clockPaint.color = Color.parseColor("#03A9F4")
        clockPaint.strokeWidth = 4f
        canvas.drawLine(centerX, centerY, minuteX, minuteY, clockPaint)
        
        // 秒针
        val secondAngle = Math.toRadians((seconds * 6 - 90).toDouble())
        val secondLength = radius * 0.85f
        val secondX = centerX + (secondLength * cos(secondAngle)).toFloat()
        val secondY = centerY + (secondLength * sin(secondAngle)).toFloat()
        
        clockPaint.color = Color.parseColor("#FF5722")
        clockPaint.strokeWidth = 2f
        canvas.drawLine(centerX, centerY, secondX, secondY, clockPaint)
    }
}