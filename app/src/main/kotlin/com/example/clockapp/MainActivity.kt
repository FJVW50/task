package com.example.clockapp

import android.Manifest
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.clockapp.R
import com.example.clockapp.component.ClockCard
import com.example.clockapp.component.LiquidButton
import com.example.clockapp.component.TimerCard
import com.example.clockapp.viewmodel.TimerViewModel
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.shapes.Capsule

class MainActivity : ComponentActivity() {

    private var selectedTimerIdForRingtone: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            MaterialTheme {
                Surface {
                    ClockApp()
                }
            }
        }
    }

    @Composable
    fun ClockApp() {
        val viewModel: TimerViewModel = viewModel()
        val context = LocalContext.current
        val backdrop = rememberLayerBackdrop()

        // 铃声选择器
        val ringtonePickerLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result: androidx.activity.result.ActivityResult ->
            if (result.resultCode == RESULT_OK && selectedTimerIdForRingtone != null) {
                val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
                viewModel.updateTimerRingtone(selectedTimerIdForRingtone!!, uri)
                selectedTimerIdForRingtone = null
            }
        }

        // 权限请求
        val audioPermissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (!isGranted) {
                // 权限被拒绝，可以显示提示信息
                // 用户可以继续使用应用，但无法选择自定义铃声
            }
        }

        // 检查并请求权限（仅 Android 13+）
        LaunchedEffect(Unit) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.READ_MEDIA_AUDIO
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    audioPermissionLauncher.launch(Manifest.permission.READ_MEDIA_AUDIO)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(id = R.color.background_primary))
        ) {
            // 背景层
            Image(
                painter = ColorPainter(colorResource(id = R.color.background_secondary)),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // 主内容
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(dimensionResource(id = R.dimen.spacing_lg)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_lg)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_xxl)))
                }

                // 时钟卡片
                item {
                    ClockCard(
                        backdrop = backdrop
                    )
                }

                // 倒计时卡片列表
                items(viewModel.timers) { timer ->
                    TimerCard(
                        timer = timer,
                        backdrop = backdrop,
                        onNameChange = { newName ->
                            viewModel.updateTimerName(timer.id, newName)
                        },
                        onTimeChange = { hours, minutes, seconds ->
                            viewModel.updateTimerTime(timer.id, hours, minutes, seconds)
                        },
                        onToggle = {
                            viewModel.toggleTimer(timer.id)
                        },
                        onReset = {
                            viewModel.resetTimer(timer.id)
                        },
                        onDelete = {
                            viewModel.removeTimer(timer.id)
                        },
                        onRingtoneSelect = {
                            selectedTimerIdForRingtone = timer.id
                            val intent = android.content.Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "选择铃声")
                                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, timer.ringtoneUri)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            }
                            ringtonePickerLauncher.launch(intent)
                        },
                        onRingtoneToggle = {
                            viewModel.toggleRingtoneEnabled(timer.id)
                        }
                    )
                }

                // 添加计时器按钮
                item {
                    LiquidButton(
                        onClick = {
                            viewModel.addTimer()
                        },
                        backdrop = backdrop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(id = R.dimen.button_height)),
                        tint = colorResource(id = R.color.accent_primary)
                    ) {
                        Text(
                            text = "+ 添加倒计时",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorResource(id = R.color.text_primary),
                            modifier = Modifier.semantics {
                                this.contentDescription = "添加新的倒计时"
                            }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_xxxl)))
                }
            }

            // 空状态提示
            if (viewModel.timers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(id = R.dimen.spacing_xl)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_md))
                    ) {
                        Text(
                            text = "暂无倒计时",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorResource(id = R.color.text_secondary)
                        )
                        Text(
                            text = "点击下方按钮添加第一个倒计时",
                            fontSize = 16.sp,
                            color = colorResource(id = R.color.text_secondary).copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}
            }
        }
    }
}