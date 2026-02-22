package com.example.mynative.ko.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.example.mynative.ko.ClockType
import com.example.mynative.ko.ResponsiveSize

@Composable
fun GlassCard(
    backdrop: LayerBackdrop,
    blurRadius: Dp,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    
    Box(
        modifier = modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(cornerRadius) },
                effects = {
                    vibrancy()
                    blur(with(density) { blurRadius.toPx() })
                    lens(with(density) { blurRadius.toPx() } * 1.25f, with(density) { blurRadius.toPx() } * 2.5f)
                },
                highlight = { Highlight.Plain },
                onDrawSurface = { drawRect(Color.White.copy(alpha = 0.12f)) }
            )
    ) {
        content()
    }
}

@Composable
fun ClockTypeSelector(
    selectedType: ClockType,
    onTypeSelected: (ClockType) -> Unit,
    onDismiss: () -> Unit,
    sizes: ResponsiveSize
) {
    val backdrop = com.kyant.backdrop.backdrops.rememberLayerBackdrop()
    val density = LocalDensity.current
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .padding(sizes.padding)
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
                    .padding(sizes.cardPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "选择时钟样式",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClockType.entries.forEach { type ->
                        FilterChip(
                            selected = type == selectedType,
                            onClick = { 
                                onTypeSelected(type)
                                onDismiss()
                            },
                            label = { 
                                Text(
                                    when (type) {
                                        ClockType.CIRCLE -> "圆形"
                                        ClockType.SQUARE -> "方形"
                                        ClockType.ROUNDED_SQUARE -> "圆角方形"
                                        ClockType.HEXAGON -> "六边形"
                                        ClockType.ENHANCED -> "增强圆形"
                                    }
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                
                TextButton(onClick = onDismiss) {
                    Text("取消", color = Color.White)
                }
            }
        }
    }
}
