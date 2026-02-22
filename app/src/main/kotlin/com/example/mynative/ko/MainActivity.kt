package com.example.mynative.ko

import android.Manifest
import android.animation.*
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.example.mynative.ko.databinding.ActivityMainBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

class MainActivity : AppCompatActivity() {
    
    private var _binding: ActivityMainBinding? = null
    private val binding: ActivityMainBinding
        get() = checkNotNull(_binding) { "Activity has been destroyed" }
    
    private lateinit var prefs: PreferencesHelper
    private lateinit var analogClock: AnalogClockView
    private lateinit var digitalClock: TextView
    private lateinit var dateText: TextView
    private lateinit var glassBackground: ImageView
    private lateinit var glassCard: CardView
    private lateinit var buttonsContainer: CardView
    private lateinit var settingsButton: MaterialButton
    private lateinit var backgroundImage: ImageView
    
    private var currentBitmap: Bitmap? = null
    private var currentCustomTypeface: Typeface? = null
    private val PICK_IMAGE_REQUEST = 1
    private val PICK_FONT_REQUEST = 2
    private val PERMISSION_REQUEST_CODE = 100
    
    private var glassAnimationPhase = 0f
    private var shimmerIntensity = 0f
    private var liquidWaveOffset = 0f
    
    private val handler = Handler(Looper.getMainLooper())
    private val updateTimeRunnable = object : Runnable {
        override fun run() {
            updateDigitalClock()
            updateGlassAnimations()
            handler.postDelayed(this, 16)
        }
    }
    
    private val liquidWavePoints = mutableListOf<Float>()
    private var waveAmplitude = 0f
    private var waveFrequency = 0f
    private var waveSpeed = 0f
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        prefs = PreferencesHelper(this)
        
        initViews()
        setupListeners()
        loadSavedSettings()
        createDefaultBackground()
        initLiquidWave()
        startClockUpdates()
        animateGlassCardEntrance()
    }
    
    private fun initViews() {
        analogClock = findViewById(R.id.analogClock)
        digitalClock = findViewById(R.id.digitalClock)
        dateText = findViewById(R.id.dateText)
        glassBackground = findViewById(R.id.glassBackground)
        glassCard = findViewById(R.id.glassCard)
        buttonsContainer = findViewById(R.id.buttonsContainer)
        settingsButton = findViewById(R.id.settingsButton)
        backgroundImage = findViewById(R.id.backgroundImage)
    }
    
    private fun initLiquidWave() {
        liquidWavePoints.clear()
        val waveCount = 50
        for (i in 0 until waveCount) {
            liquidWavePoints.add(i.toFloat())
        }
        waveAmplitude = 20f
        waveFrequency = 0.02f
        waveSpeed = 2f
    }
    
    private fun setupListeners() {
        settingsButton.setOnClickListener {
            showSettingsDialog()
        }
    }
    
    private fun showSettingsDialog() {
        val settingsOptions = arrayOf(
            "模糊程度 (${prefs.blurRadius})",
            "表盘形状",
            "字体设置",
            "上传背景图片"
        )
        
        MaterialAlertDialogBuilder(this)
            .setTitle("设置")
            .setItems(settingsOptions) { _, which ->
                when (which) {
                    0 -> showBlurDialog()
                    1 -> showShapeDialog()
                    2 -> showFontDialog()
                    3 -> checkPermissionAndOpenPicker()
                }
            }
            .show()
    }
    
    private fun showBlurDialog() {
        var blurProgress = prefs.blurRadius
        
        val blurView = layoutInflater.inflate(R.layout.dialog_blur, null)
        val blurSeekBar = blurView.findViewById<android.widget.SeekBar>(R.id.blurSeekBar)
        val blurLabel = blurView.findViewById<android.widget.TextView>(R.id.blurLabel)
        
        blurSeekBar.progress = blurProgress
        blurLabel.text = "模糊程度: $blurProgress"
        
        blurSeekBar.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                blurLabel.text = "模糊程度: $progress"
                blurProgress = progress
                if (fromUser) {
                    applyBlurToCard(progress)
                    triggerGlassPulseEffect()
                }
            }
            
            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
        })
        
        MaterialAlertDialogBuilder(this)
            .setTitle("设置模糊程度")
            .setView(blurView)
            .setPositiveButton("确定") { _, _ ->
                prefs.blurRadius = blurProgress
                applyBlurToCard(blurProgress)
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun triggerGlassPulseEffect() {
        val pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 500
            interpolator = DecelerateInterpolator()
            addUpdateListener { animator ->
                val value = animator.animatedValue as Float
                val sinValue = sin(value * Math.PI.toFloat()).toFloat()
                glassCard.alpha = 0.8f + sinValue * 0.2f
                glassCard.cardElevation = 8f + sinValue * 4f
            }
        }
        pulseAnimator.start()
    }
    
    private fun animateGlassCardEntrance() {
        glassCard.alpha = 0f
        glassCard.scaleX = 0.8f
        glassCard.scaleY = 0.8f
        
        val alphaAnimator = ObjectAnimator.ofFloat(glassCard, "alpha", 0f, 1f)
        val scaleXAnimator = ObjectAnimator.ofFloat(glassCard, "scaleX", 0.8f, 1f)
        val scaleYAnimator = ObjectAnimator.ofFloat(glassCard, "scaleY", 0.8f, 1f)
        
        val animatorSet = AnimatorSet()
        animatorSet.playTogether(alphaAnimator, scaleXAnimator, scaleYAnimator)
        animatorSet.duration = 800
        animatorSet.interpolator = DecelerateInterpolator()
        animatorSet.start()
        
        buttonsContainer.alpha = 0f
        buttonsContainer.postDelayed({
            val buttonsAlphaAnimator = ObjectAnimator.ofFloat(buttonsContainer, "alpha", 0f, 1f)
            buttonsAlphaAnimator.duration = 500
            buttonsAlphaAnimator.start()
        }, 300)
    }
    
    private fun updateGlassAnimations() {
        glassAnimationPhase += 0.016f
        shimmerIntensity = (sin(glassAnimationPhase * 2f).toFloat() + 1f) * 0.5f
        liquidWaveOffset += waveSpeed
        
        updateDynamicGlassBackground()
    }
    
    private fun updateDynamicGlassBackground() {
        shimmerIntensity = (sin(glassAnimationPhase * 2f).toFloat() + 1f) * 0.5f
    }
    
    private fun loadSavedSettings() {
        val savedBlurRadius = prefs.blurRadius
        applyBlurToCard(savedBlurRadius)
        
        when (prefs.clockShape) {
            PreferencesHelper.SHAPE_SQUARE -> 
                analogClock.setShape(AnalogClockView.Shape.SQUARE)
            PreferencesHelper.SHAPE_ROUNDED_SQUARE -> 
                analogClock.setShape(AnalogClockView.Shape.ROUNDED_SQUARE)
            PreferencesHelper.SHAPE_HEXAGON -> 
                analogClock.setShape(AnalogClockView.Shape.HEXAGON)
            else -> 
                analogClock.setShape(AnalogClockView.Shape.CIRCLE)
        }
        
        loadSavedFont()
    }
    
    private fun loadSavedFont() {
        val fontType = prefs.fontType
        val customFontPath = prefs.customFontPath
        
        when (fontType) {
            PreferencesHelper.FONT_SANS_SERIF -> {
                digitalClock.typeface = Typeface.SANS_SERIF
                dateText.typeface = Typeface.SANS_SERIF
            }
            PreferencesHelper.FONT_SERIF -> {
                digitalClock.typeface = Typeface.SERIF
                dateText.typeface = Typeface.SERIF
            }
            PreferencesHelper.FONT_MONOSPACE -> {
                digitalClock.typeface = Typeface.MONOSPACE
                dateText.typeface = Typeface.MONOSPACE
            }
            PreferencesHelper.FONT_SANS_LIGHT -> {
                val typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
                digitalClock.typeface = typeface
                dateText.typeface = typeface
            }
            PreferencesHelper.FONT_SANS_CONDENSED -> {
                val typeface = Typeface.create("sans-serif-condensed", Typeface.NORMAL)
                digitalClock.typeface = typeface
                dateText.typeface = typeface
            }
            PreferencesHelper.FONT_CUSTOM -> {
                customFontPath?.let { path ->
                    try {
                        val file = File(path)
                        if (file.exists()) {
                            currentCustomTypeface = Typeface.createFromFile(file.absolutePath)
                            digitalClock.typeface = currentCustomTypeface
                            dateText.typeface = currentCustomTypeface
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            else -> {
                digitalClock.typeface = Typeface.MONOSPACE
                dateText.typeface = Typeface.DEFAULT
            }
        }
    }
    
    private fun showShapeDialog() {
        val shapes = arrayOf("圆形", "方形", "圆角方形", "六边形")
        var currentSelection = prefs.clockShape
        
        MaterialAlertDialogBuilder(this)
            .setTitle("选择表盘形状")
            .setSingleChoiceItems(shapes, currentSelection) { dialog, which ->
                currentSelection = which
            }
            .setPositiveButton("确定") { _, _ ->
                changeClockShape(currentSelection)
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun changeClockShape(shapeIndex: Int) {
        prefs.clockShape = shapeIndex
        when (shapeIndex) {
            PreferencesHelper.SHAPE_SQUARE -> 
                analogClock.setShape(AnalogClockView.Shape.SQUARE)
            PreferencesHelper.SHAPE_ROUNDED_SQUARE -> 
                analogClock.setShape(AnalogClockView.Shape.ROUNDED_SQUARE)
            PreferencesHelper.SHAPE_HEXAGON -> 
                analogClock.setShape(AnalogClockView.Shape.HEXAGON)
            else -> 
                analogClock.setShape(AnalogClockView.Shape.CIRCLE)
        }
        triggerGlassPulseEffect()
    }
    
    private fun showFontDialog() {
        val fontOptions = arrayOf("从文件选择", "恢复默认字体", "系统字体列表")
        
        MaterialAlertDialogBuilder(this)
            .setTitle("字体设置")
            .setItems(fontOptions) { _, which ->
                when (which) {
                    0 -> openFontPicker()
                    1 -> resetToDefaultFont()
                    2 -> showSystemFontsDialog()
                }
            }
            .show()
    }
    
    private fun openFontPicker() {
        checkFontPermissionAndOpenPicker()
    }
    
    private fun checkFontPermissionAndOpenPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO) 
                == PackageManager.PERMISSION_GRANTED) {
                openFontFilePicker()
            } else {
                requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_AUDIO), PERMISSION_REQUEST_CODE + 1)
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                == PackageManager.PERMISSION_GRANTED) {
                openFontFilePicker()
            } else {
                requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), PERMISSION_REQUEST_CODE + 1)
            }
        }
    }
    
    private fun openFontFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-otf"))
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(Intent.createChooser(intent, "选择字体文件"), PICK_FONT_REQUEST)
    }
    
    private fun showSystemFontsDialog() {
        val systemFonts = arrayOf(
            "默认字体",
            "Sans Serif",
            "Serif",
            "Monospace",
            "Sans Serif Light",
            "Sans Serif Condensed"
        )
        
        var selectedFont = prefs.fontType
        
        MaterialAlertDialogBuilder(this)
            .setTitle("选择系统字体")
            .setSingleChoiceItems(systemFonts, selectedFont) { _, which ->
                selectedFont = which
            }
            .setPositiveButton("确定") { _, _ ->
                applySystemFont(selectedFont)
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun applySystemFont(fontIndex: Int) {
        prefs.fontType = fontIndex
        currentCustomTypeface = null
        
        val typeface = when (fontIndex) {
            PreferencesHelper.FONT_SANS_SERIF -> Typeface.SANS_SERIF
            PreferencesHelper.FONT_SERIF -> Typeface.SERIF
            PreferencesHelper.FONT_MONOSPACE -> Typeface.MONOSPACE
            PreferencesHelper.FONT_SANS_LIGHT -> Typeface.create("sans-serif-light", Typeface.NORMAL)
            PreferencesHelper.FONT_SANS_CONDENSED -> Typeface.create("sans-serif-condensed", Typeface.NORMAL)
            else -> Typeface.DEFAULT
        }
        
        digitalClock.typeface = typeface
        dateText.typeface = typeface
        analogClock.setClockTypeface(typeface)
        
        Toast.makeText(this, "字体已更改", Toast.LENGTH_SHORT).show()
    }
    
    private fun resetToDefaultFont() {
        prefs.fontType = PreferencesHelper.FONT_DEFAULT
        prefs.customFontPath = null
        currentCustomTypeface = null
        
        digitalClock.typeface = Typeface.MONOSPACE
        dateText.typeface = Typeface.DEFAULT
        analogClock.setClockTypeface(null)
        
        Toast.makeText(this, "已恢复默认字体", Toast.LENGTH_SHORT).show()
    }
    
    private fun createDefaultBackground() {
        val defaultBitmap = createAdvancedGradientBitmap(800, 1200)
        currentBitmap = defaultBitmap
        backgroundImage.setImageBitmap(defaultBitmap)
        backgroundImage.visibility = ImageView.VISIBLE
        applyBlurToCard(prefs.blurRadius)
    }
    
    private fun createAdvancedGradientBitmap(width: Int, height: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        val gradientColors = intArrayOf(
            0xFFFF6B6B.toInt(),
            0xFF4ECDC4.toInt(),
            0xFF45B7D1.toInt(),
            0xFF96CEB4.toInt(),
            0xFFFFE194.toInt(),
            0xFFDDA0DD.toInt()
        )
        
        val gradient = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            gradientColors, null,
            Shader.TileMode.CLAMP
        )
        
        val paint = android.graphics.Paint().apply {
            shader = gradient
        }
        
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        
        paint.shader = null
        val spotColors = intArrayOf(
            0xFFFFFFFF.toInt(),
            0xFFE0FFFF.toInt(),
            0xFFFFE0E0.toInt()
        )
        
        for (i in 0 until 15) {
            val x = (0 until width).random().toFloat()
            val y = (0 until height).random().toFloat()
            val r = (40 until 100).random().toFloat()
            val color = spotColors[i % spotColors.size]
            
            paint.color = color
            paint.alpha = 60
            paint.maskFilter = BlurMaskFilter(r * 0.5f, BlurMaskFilter.Blur.NORMAL)
            canvas.drawCircle(x, y, r, paint)
        }
        
        paint.maskFilter = null
        
        paint.strokeWidth = 1f
        paint.color = Color.parseColor("#10FFFFFF")
        val gridSize = 100
        for (x in 0 until width step gridSize) {
            canvas.drawLine(x.toFloat(), 0f, x.toFloat(), height.toFloat(), paint)
        }
        for (y in 0 until height step gridSize) {
            canvas.drawLine(0f, y.toFloat(), width.toFloat(), y.toFloat(), paint)
        }
        
        return bitmap
    }
    
    private fun checkPermissionAndOpenPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) 
                == PackageManager.PERMISSION_GRANTED) {
                openImagePicker()
            } else {
                requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_IMAGES), PERMISSION_REQUEST_CODE)
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                == PackageManager.PERMISSION_GRANTED) {
                openImagePicker()
            } else {
                requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), PERMISSION_REQUEST_CODE)
            }
        }
    }
    
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }
    
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker()
            } else {
                Toast.makeText(this, "需要权限才能选择图片", Toast.LENGTH_SHORT).show()
            }
        } else if (requestCode == PERMISSION_REQUEST_CODE + 1) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openFontFilePicker()
            } else {
                Toast.makeText(this, "需要权限才能选择字体", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK) {
            val selectedImageUri: Uri? = data?.data
            selectedImageUri?.let { uri ->
                try {
                    val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
                    val scaledBitmap = Bitmap.createScaledBitmap(bitmap, 800, 1200, true)
                    currentBitmap = scaledBitmap
                    backgroundImage.setImageBitmap(scaledBitmap)
                    backgroundImage.visibility = ImageView.VISIBLE
                    
                    applyBlurToCard(prefs.blurRadius)
                    
                    animateImageLoad()
                    
                    prefs.lastBackgroundPath = uri.toString()
                    
                    Toast.makeText(this, "图片上传成功！", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "图片加载失败", Toast.LENGTH_SHORT).show()
                }
            }
        } else if (requestCode == PICK_FONT_REQUEST && resultCode == RESULT_OK) {
            val fontUri: Uri? = data?.data
            fontUri?.let { uri ->
                try {
                    val inputStream = contentResolver.openInputStream(uri)
                    val fontData = inputStream?.readBytes() ?: return@let
                    
                    val tempFile = File(cacheDir, "custom_font.ttf")
                    tempFile.writeBytes(fontData)
                    
                    currentCustomTypeface = Typeface.createFromFile(tempFile.absolutePath)
                    
                    digitalClock.typeface = currentCustomTypeface
                    dateText.typeface = currentCustomTypeface
                    analogClock.setClockTypeface(currentCustomTypeface)
                    
                    prefs.fontType = PreferencesHelper.FONT_CUSTOM
                    prefs.customFontPath = tempFile.absolutePath
                    
                    Toast.makeText(this, "字体已应用", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "字体加载失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun animateImageLoad() {
        backgroundImage.alpha = 0f
        backgroundImage.scaleX = 1.1f
        backgroundImage.scaleY = 1.1f
        
        val alphaAnimator = ObjectAnimator.ofFloat(backgroundImage, "alpha", 0f, 1f)
        val scaleXAnimator = ObjectAnimator.ofFloat(backgroundImage, "scaleX", 1.1f, 1f)
        val scaleYAnimator = ObjectAnimator.ofFloat(backgroundImage, "scaleY", 1.1f, 1f)
        
        val animatorSet = AnimatorSet()
        animatorSet.playTogether(alphaAnimator, scaleXAnimator, scaleYAnimator)
        animatorSet.duration = 600
        animatorSet.interpolator = DecelerateInterpolator()
        animatorSet.start()
    }
    
    private fun applyBlurToCard(blurRadius: Int) {
        currentBitmap?.let { sourceBitmap ->
            try {
                val cardWidth = 300
                val cardHeight = 400
                
                val blurredBitmap = Bitmap.createBitmap(cardWidth, cardHeight, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(blurredBitmap)
                
                val scaleX = cardWidth.toFloat() / sourceBitmap.width
                val scaleY = cardHeight.toFloat() / sourceBitmap.height
                val scale = scaleX.coerceAtLeast(scaleY)
                
                val scaledWidth = (sourceBitmap.width * scale).toInt()
                val scaledHeight = (sourceBitmap.height * scale).toInt()
                
                val x = (cardWidth - scaledWidth) / 2f
                val y = (cardHeight - scaledHeight) / 2f
                
                val destRect = android.graphics.RectF(x, y, x + scaledWidth, y + scaledHeight)
                canvas.drawBitmap(sourceBitmap, null, destRect, null)
                
                applyBlur(blurredBitmap, blurRadius)
                
                addLiquidEffectLayer(canvas, cardWidth, cardHeight)
                
                glassBackground.setImageBitmap(blurredBitmap)
                
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun addLiquidEffectLayer(canvas: Canvas, width: Int, height: Int) {
        val liquidPaint = Paint().apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#15FFFFFF")
            maskFilter = BlurMaskFilter(10f, BlurMaskFilter.Blur.NORMAL)
        }
        
        for (i in 0 until 5) {
            val x = Random().nextFloat() * width
            val y = Random().nextFloat() * height
            val r = Random().nextFloat() * 30 + 10
            canvas.drawCircle(x, y, r, liquidPaint)
        }
        
        liquidPaint.maskFilter = null
    }
    
    private fun updateDigitalClock() {
        val calendar = Calendar.getInstance()
        
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val currentTime = timeFormat.format(calendar.time)
        
        val dateFormat = SimpleDateFormat("yyyy-MM-dd EEEE", Locale.getDefault())
        val currentDate = dateFormat.format(calendar.time)
        
        digitalClock.text = currentTime
        dateText.text = currentDate
        
        digitalClock.setShadowLayer(
            8f, 
            2f, 
            2f, 
            Color.parseColor("#40000000")
        )
        dateText.setShadowLayer(
            6f, 
            2f, 
            2f, 
            Color.parseColor("#40000000")
        )
    }
    
    private fun startClockUpdates() {
        handler.post(updateTimeRunnable)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateTimeRunnable)
        _binding = null
    }
    
    public external fun applyBlur(bitmap: Bitmap, radius: Int)
    external fun stringFromJNI(): String

    companion object {
        init {
            System.loadLibrary("myapplication")
        }
    }
}
