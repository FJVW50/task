package com.example.mynative.ko.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.example.mynative.ko.ResponsiveSize

@Composable
fun SettingsPanel(
    backdrop: Backdrop,
    onDismiss: () -> Unit,
    sizes: ResponsiveSize,
) {
    var selectedFont by remember { mutableStateOf("默认") }
    var selectedWallpaper by remember { mutableStateOf("默认") }
    var blurLevel by remember { mutableStateOf(0.5f) }
    var enableSound by remember { mutableStateOf(true) }
    var enableVibration by remember { mutableStateOf(true) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(sizes.padding)
                .widthIn(max = 500.dp)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { RoundedCornerShape(sizes.cornerRadius) },
                    effects = {
                        vibrancy()
                        blur(with(density) { sizes.blurRadius.toPx() } * 0.75f)
                        lens(with(density) { sizes.blurRadius.toPx() } * 1f, with(density) { sizes.blurRadius.toPx() } * 2f)
                    },
                    highlight = { Highlight.Plain },
                    onDrawSurface = { drawRect(Color.White.copy(alpha = 0.15f)) }
                )
        ) {
            Column(
                modifier = Modifier
                    .padding(sizes.cardPadding)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 标题栏
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "设置",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "关闭", tint = Color.White)
                    }
                }
                
                Divider(color = Color.White.copy(alpha = 0.2f))
                
                // 字体设置
                SettingSection(
                    title = "字体设置",
                    icon = Icons.Default.FontDownload,
                    content = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("默认", "系统字体", "自定义字体").forEach { font ->
                                SettingOption(
                                    title = font,
                                    selected = selectedFont == font,
                                    onClick = { selectedFont = font },
                                    backdrop = backdrop
                                )
                            }
                        }
                    }
                )
                
                Divider(color = Color.White.copy(alpha = 0.2f))
                
                // 壁纸设置
                SettingSection(
                    title = "壁纸设置",
                    icon = Icons.Default.Wallpaper,
                    content = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("默认", "渐变蓝", "深色星空", "极简白").forEach { wallpaper ->
                                SettingOption(
                                    title = wallpaper,
                                    selected = selectedWallpaper == wallpaper,
                                    onClick = { selectedWallpaper = wallpaper },
                                    backdrop = backdrop
                                )
                            }
                        }
                    }
                )
                
                Divider(color = Color.White.copy(alpha = 0.2f))
                
                // 模糊程度
                SettingSection(
                    title = "模糊程度",
                    icon = Icons.Default.BlurOn,
                    content = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "当前强度: ${(blurLevel * 100).toInt()}%",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            LiquidSlider(
                                value = { blurLevel },
                                onValueChange = { blurLevel = it },
                                valueRange = 0f..1f,
                                visibilityThreshold = 0.001f,
                                backdrop = backdrop
                            )
                        }
                    }
                )
                
                Divider(color = Color.White.copy(alpha = 0.2f))
                
                // 声音设置
                SettingSection(
                    title = "声音设置",
                    icon = Icons.Default.VolumeUp,
                    content = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "启用声音",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            LiquidToggle(
                                selected = { enableSound },
                                onSelect = { enableSound = it },
                                backdrop = backdrop
                            )
                        }
                    }
                )
                
                Divider(color = Color.White.copy(alpha = 0.2f))
                
                // 振动设置
                SettingSection(
                    title = "振动设置",
                    icon = Icons.Default.Vibration,
                    content = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "启用振动",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            LiquidToggle(
                                selected = { enableVibration },
                                onSelect = { enableVibration = it },
                                backdrop = backdrop
                            )
                        }
                    }
                )
                
                Divider(color = Color.White.copy(alpha = 0.2f))
                
                // 系统信息
                SettingSection(
                    title = "系统信息",
                    icon = Icons.Default.Info,
                    content = {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            InfoItem("Android 版本", Build.VERSION.RELEASE)
                            InfoItem("API 级别", Build.VERSION.SDK_INT.toString())
                            InfoItem("模糊技术", getBlurTechName())
                        }
                    }
                )
                
                // 关闭按钮
                LiquidButton(
                    onClick = onDismiss,
                    backdrop = backdrop,
                    surfaceColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("关闭", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun SettingSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
        content()
    }
}

@Composable
fun SettingOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    backdrop: Backdrop
) {
    LiquidCard(
        backdrop = backdrop,
        onClick = onClick,
        cornerRadius = 8.dp,
        surfaceColor = if (selected) 
            Color(0xFF4ECDC4).copy(alpha = 0.3f) 
        else 
            Color.White.copy(alpha = 0.1f),
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge
            )
            
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF4ECDC4))
            }
        }
    }
}

@Composable
fun InfoItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun getBlurTechName(): String {
    return when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> "硬件加速 (RenderEffect)"
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> "硬件加速模糊 (API 31+)"
        else -> "C++ Native模糊"
    }
}
