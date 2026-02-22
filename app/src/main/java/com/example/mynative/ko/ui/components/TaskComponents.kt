package com.example.mynative.ko.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mynative.ko.model.*
import com.example.mynative.ko.viewmodel.TaskViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun TaskListContent(
    viewModel: TaskViewModel,
    cardPadding: Dp,
    backdrop: com.kyant.backdrop.Backdrop,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.tasks.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(cardPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 标题栏
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "待办事项",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            
            LiquidButton(
                onClick = { showAddDialog = true },
                backdrop = backdrop,
                surfaceColor = Color.White.copy(alpha = 0.2f)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("添加", color = Color.White)
            }
        }
        
        // 待办列表
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = tasks,
                key = { it.id }
            ) { task ->
                when (task) {
                    is NormalTask -> NormalTaskCard(
                        task = task,
                        onComplete = viewModel::toggleNormalTask,
                        onDelete = viewModel::deleteTask,
                        backdrop = backdrop
                    )
                    is CountdownTask -> CountdownTaskCard(
                        task = task,
                        onToggle = viewModel::toggleCountdown,
                        onReset = { viewModel.toggleCountdown(task.id) },
                        onToggleSound = viewModel::toggleSound,
                        onDelete = viewModel::deleteTask,
                        backdrop = backdrop
                    )
                }
            }
        }
    }
    
    // 添加待办对话框
    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onAddNormal = viewModel::addNormalTask,
            onAddCountdown = viewModel::addCountdownTask,
            backdrop = backdrop
        )
    }
}

@Composable
fun NormalTaskCard(
    task: NormalTask,
    onComplete: (String) -> Unit,
    onDelete: (String) -> Unit,
    backdrop: com.kyant.backdrop.Backdrop
) {
    LiquidCard(
        backdrop = backdrop,
        onClick = { onComplete(task.id) },
        cornerRadius = 12.dp,
        surfaceColor = Color.White.copy(alpha = 0.1f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = { onComplete(task.id) },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary
                    )
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (task.isCompleted) 
                        Color.White.copy(alpha = 0.5f) 
                    else 
                        Color.White,
                    textDecoration = if (task.isCompleted) 
                        TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            IconButton(
                onClick = { onDelete(task.id) },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun CountdownTaskCard(
    task: CountdownTask,
    onToggle: (String) -> Unit,
    onReset: (String) -> Unit,
    onToggleSound: (String) -> Unit,
    onDelete: (String) -> Unit,
    backdrop: com.kyant.backdrop.Backdrop
) {
    val surfaceColor = when (task.state) {
        CountdownState.RUNNING -> Color(0xFF4ECDC4).copy(alpha = 0.3f)
        CountdownState.FINISHED -> Color(0xFFFF6B6B).copy(alpha = 0.3f)
        else -> Color.White.copy(alpha = 0.1f)
    }
    
    LiquidCard(
        backdrop = backdrop,
        cornerRadius = 12.dp,
        surfaceColor = surfaceColor
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 标题和删除按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                
                IconButton(
                    onClick = { onDelete(task.id) },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "删除",
                        tint = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
            
            // 倒计时显示
            Text(
                text = task.formattedTime,
                style = MaterialTheme.typography.headlineMedium,
                color = when (task.state) {
                    CountdownState.FINISHED -> Color(0xFFFF6B6B)
                    CountdownState.RUNNING -> Color(0xFF4ECDC4)
                    else -> Color.White
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            
            // 进度条
            LinearProgressIndicator(
                progress = { task.progress },
                modifier = Modifier.fillMaxWidth(),
                color = when (task.state) {
                    CountdownState.RUNNING -> Color(0xFF4ECDC4)
                    CountdownState.FINISHED -> Color(0xFFFF6B6B)
                    else -> Color.White.copy(alpha = 0.3f)
                }
            )
            
            // 控制按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // 开始/暂停按钮
                IconButton(
                    onClick = { onToggle(task.id) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = when (task.state) {
                            CountdownState.RUNNING -> Icons.Default.Pause
                            else -> Icons.Default.PlayArrow
                        },
                        contentDescription = if (task.state == CountdownState.RUNNING) "暂停" else "开始",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                
                // 重置按钮
                IconButton(
                    onClick = { onReset(task.id) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "重置",
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                // 铃声开关
                IconButton(
                    onClick = { onToggleSound(task.id) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (task.soundEnabled) 
                            Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = if (task.soundEnabled) "静音" else "响铃",
                        tint = if (task.soundEnabled) 
                            Color.White 
                        else 
                            Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAddNormal: (String) -> Unit,
    onAddCountdown: (String, Long) -> Unit,
    backdrop: com.kyant.backdrop.Backdrop
) {
    var taskTitle by remember { mutableStateOf("") }
    var taskType by remember { mutableStateOf("normal") }
    var durationHours by remember { mutableStateOf(0) }
    var durationMinutes by remember { mutableStateOf(1) }
    var durationSeconds by remember { mutableStateOf(0) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加新待办") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    label = { Text("标题") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                // 任务类型选择
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = taskType == "normal",
                        onClick = { taskType = "normal" },
                        label = { Text("普通") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                    
                    FilterChip(
                        selected = taskType == "countdown",
                        onClick = { taskType = "countdown" },
                        label = { Text("倒计时") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
                
                // 倒计时设置
                if (taskType == "countdown") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "设置时长",
                                style = MaterialTheme.typography.labelLarge
                            )
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                TimeSelector(
                                    value = durationHours,
                                    onValueChange = { durationHours = it },
                                    label = "时",
                                    max = 23
                                )
                                
                                TimeSelector(
                                    value = durationMinutes,
                                    onValueChange = { durationMinutes = it },
                                    label = "分",
                                    max = 59
                                )
                                
                                TimeSelector(
                                    value = durationSeconds,
                                    onValueChange = { durationSeconds = it },
                                    label = "秒",
                                    max = 59
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (taskTitle.isNotBlank()) {
                        if (taskType == "normal") {
                            onAddNormal(taskTitle)
                        } else {
                            val duration = (durationHours * 3600 + 
                                          durationMinutes * 60 + 
                                          durationSeconds) * 1000L
                            if (duration > 0) {
                                onAddCountdown(taskTitle, duration)
                            }
                        }
                        onDismiss()
                    }
                },
                enabled = taskTitle.isNotBlank() && 
                          (taskType != "countdown" || 
                           (durationHours + durationMinutes + durationSeconds) > 0)
            ) {
                Text("添加")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
fun TimeSelector(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String,
    max: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = { onValueChange((value + 1).coerceAtMost(max)) },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(Icons.Default.ArrowDropUp, null)
        }
        
        Text(
            text = String.format("%02d", value),
            style = MaterialTheme.typography.titleLarge
        )
        
        IconButton(
            onClick = { onValueChange((value - 1).coerceAtLeast(0)) },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(Icons.Default.ArrowDropDown, null)
        }
        
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
