package com.example.mynative.ko

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.example.mynative.ko.ui.theme.GlassClockTheme
import com.example.mynative.ko.ui.components.*
import com.example.mynative.ko.viewmodel.TaskViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MainActivityCompose : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GlassClockTheme {
                MainScreen()
            }
        }
    }
}

fun getBlurTechName(): String {
    return when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> "硬件加速 (RenderEffect)"
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> "硬件加速模糊 (API 31+)"
        else -> "C++ Native模糊"
    }
}

data class ResponsiveSize(
    val isPortrait: Boolean,
    val isSmallScreen: Boolean,
    val isLargeScreen: Boolean,
    val screenWidth: Dp,
    val screenHeight: Dp,
    val padding: Dp,
    val cardPadding: Dp,
    val clockSize: Dp,
    val timeFontSize: androidx.compose.ui.unit.TextUnit,
    val dateFontSize: androidx.compose.ui.unit.TextUnit,
    val titleFontSize: androidx.compose.ui.unit.TextUnit,
    val cornerRadius: Dp,
    val blurRadius: Dp,
    val buttonSize: Dp
)

@Composable
fun ResponsiveSizes(): ResponsiveSize {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp
    val isPortrait = configuration.orientation == android.content.res.Configuration.ORIENTATION_PORTRAIT
    val isSmallScreen = screenWidth < 360.dp
    val isLargeScreen = screenWidth > 600.dp

    return ResponsiveSize(
        isPortrait = isPortrait,
        isSmallScreen = isSmallScreen,
        isLargeScreen = isLargeScreen,
        screenWidth = screenWidth,
        screenHeight = screenHeight,
        padding = if (isSmallScreen) 12.dp else if (isLargeScreen) 32.dp else 24.dp,
        cardPadding = if (isSmallScreen) 16.dp else if (isLargeScreen) 40.dp else 32.dp,
        clockSize = when {
            isSmallScreen -> if (isPortrait) 180.dp else 140.dp
            isLargeScreen -> if (isPortrait) 320.dp else 280.dp
            else -> if (isPortrait) 280.dp else 220.dp
        },
        timeFontSize = when {
            isSmallScreen -> 36.sp
            isLargeScreen -> 56.sp
            else -> 48.sp
        },
        dateFontSize = when {
            isSmallScreen -> 14.sp
            isLargeScreen -> 20.sp
            else -> 18.sp
        },
        titleFontSize = when {
            isSmallScreen -> 18.sp
            isLargeScreen -> 28.sp
            else -> 24.sp
        },
        cornerRadius = if (isSmallScreen) 16.dp else if (isLargeScreen) 40.dp else 32.dp,
        blurRadius = if (isSmallScreen) 8.dp else if (isLargeScreen) 20.dp else 16.dp,
        buttonSize = if (isSmallScreen) 48.dp else if (isLargeScreen) 64.dp else 56.dp
    )
}

@Composable
fun MainScreen(
    taskViewModel: TaskViewModel = viewModel()
) {
    val sizes = ResponsiveSizes()
    val backdrop = rememberLayerBackdrop()

    var showSettings by remember { mutableStateOf(false) }
    var showClockSelector by remember { mutableStateOf(false) }
    var selectedClockType by remember { mutableStateOf(ClockType.CIRCLE) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1a1a2e),
                        Color(0xFF16213e),
                        Color(0xFF0f3460)
                    )
                )
            )
    ) {
        // 顶部设置按钮
        Box(
            modifier = Modifier
                .padding(sizes.padding)
                .size(sizes.buttonSize),
            contentAlignment = Alignment.Center
        ) {
            SettingsButtonContent(
                onClick = { showSettings = !showSettings },
                sizes = sizes
            )
        }

        // 主内容区域
        if (sizes.isLargeScreen) {
            TabletLayout(
                sizes = sizes,
                selectedClockType = selectedClockType,
                onClockTypeChange = { selectedClockType = it },
                taskViewModel = taskViewModel,
                onClockSelectorClick = { showClockSelector = true }
            )
        } else {
            PhoneLayout(
                sizes = sizes,
                selectedClockType = selectedClockType,
                onClockTypeChange = { selectedClockType = it },
                taskViewModel = taskViewModel,
                onClockSelectorClick = { showClockSelector = true }
            )
        }

        // 设置面板
        if (showSettings) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.BottomCenter
            ) {
                SettingsPanelContent(
                    backdrop = backdrop,
                    sizes = sizes,
                    onDismiss = { showSettings = false }
                )
            }
        }

        // 时钟类型选择器
        if (showClockSelector) {
            ClockTypeSelector(
                selectedType = selectedClockType,
                onTypeSelected = { selectedClockType = it },
                onDismiss = { showClockSelector = false },
                sizes = sizes
            )
        }
    }
}

@Composable
fun SettingsButtonContent(
    onClick: () -> Unit,
    sizes: ResponsiveSize
) {
    val backdrop = rememberLayerBackdrop()
    val animationScope = rememberCoroutineScope()
    val offsetAnimation = remember { Animatable(Offset.Zero, Offset.VectorConverter) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(12.dp) },
                effects = {
                    vibrancy()
                    blur(with(density) { sizes.blurRadius.toPx() } * 0.5f)
                    lens(with(density) { sizes.blurRadius.toPx() } * 0.75f, with(density) { sizes.blurRadius.toPx() } * 1.5f)
                },
                highlight = { Highlight.Plain },
                onDrawSurface = { drawRect(Color.White.copy(alpha = 0.15f)) }
            )
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, _, _ ->
                    animationScope.launch {
                        offsetAnimation.snapTo(offsetAnimation.value + pan)
                    }
                }
            }
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "设置",
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(sizes.buttonSize * 0.5f)
            )
        }
    }
}

@Composable
fun PhoneLayout(
    sizes: ResponsiveSize,
    selectedClockType: ClockType,
    onClockTypeChange: (ClockType) -> Unit,
    taskViewModel: TaskViewModel,
    onClockSelectorClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(sizes.padding),
        verticalArrangement = Arrangement.spacedBy(sizes.padding)
    ) {
        ClockSection(
            sizes = sizes,
            clockType = selectedClockType,
            onClockSelectorClick = onClockSelectorClick,
            modifier = Modifier.weight(1f)
        )

        TaskSection(
            sizes = sizes,
            taskViewModel = taskViewModel,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun TabletLayout(
    sizes: ResponsiveSize,
    selectedClockType: ClockType,
    onClockTypeChange: (ClockType) -> Unit,
    taskViewModel: TaskViewModel,
    onClockSelectorClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(sizes.padding),
        horizontalArrangement = Arrangement.spacedBy(sizes.padding)
    ) {
        ClockSection(
            sizes = sizes,
            clockType = selectedClockType,
            onClockSelectorClick = onClockSelectorClick,
            modifier = Modifier.weight(1f)
        )

        TaskSection(
            sizes = sizes,
            taskViewModel = taskViewModel,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ClockSection(
    sizes: ResponsiveSize,
    clockType: ClockType,
    onClockSelectorClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backdrop = rememberLayerBackdrop()

    GlassCard(
        backdrop = backdrop,
        blurRadius = sizes.blurRadius,
        cornerRadius = sizes.cornerRadius,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(sizes.cardPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(sizes.cardPadding * 0.5f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "时钟",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = sizes.titleFontSize,
                    fontWeight = FontWeight.SemiBold
                )

                IconButton(
                    onClick = onClockSelectorClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "切换时钟样式",
                        tint = Color.White.copy(alpha = 0.7f)
                    )
                }
            }

            ClockDisplay(
                clockType = clockType,
                size = sizes.clockSize,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun TaskSection(
    sizes: ResponsiveSize,
    taskViewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val backdrop = rememberLayerBackdrop()

    GlassCard(
        backdrop = backdrop,
        blurRadius = sizes.blurRadius,
        cornerRadius = sizes.cornerRadius,
        modifier = modifier
    ) {
        TaskListContent(
            backdrop = backdrop,
            viewModel = taskViewModel,
            cardPadding = sizes.cardPadding
        )
    }
}

@Composable
fun ClockDisplay(
    clockType: ClockType,
    size: Dp,
    modifier: Modifier = Modifier
) {
    when (clockType) {
        ClockType.CIRCLE -> LiquidGlassClock(
            size = size,
            shape = ClockShape.CIRCLE,
            modifier = modifier
        )
        ClockType.SQUARE -> LiquidGlassClock(
            size = size,
            shape = ClockShape.SQUARE,
            modifier = modifier
        )
        ClockType.ROUNDED_SQUARE -> LiquidGlassClock(
            size = size,
            shape = ClockShape.ROUNDED_SQUARE,
            modifier = modifier
        )
        ClockType.HEXAGON -> LiquidGlassClock(
            size = size,
            shape = ClockShape.HEXAGON,
            modifier = modifier
        )
        ClockType.ENHANCED -> LiquidGlassClock(
            size = size,
            shape = ClockShape.CIRCLE,
            enhanced = true,
            modifier = modifier
        )
    }
}

@Composable
fun SettingsPanelContent(
    backdrop: com.kyant.backdrop.Backdrop,
    sizes: ResponsiveSize,
    onDismiss: () -> Unit
) {
    SettingsPanel(
        onDismiss = onDismiss,
        sizes = sizes,
        backdrop = backdrop
    )
}

enum class ClockType {
    CIRCLE,
    SQUARE,
    ROUNDED_SQUARE,
    HEXAGON,
    ENHANCED
}