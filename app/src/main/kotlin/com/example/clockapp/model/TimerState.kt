package com.example.clockapp.model

import android.net.Uri
import java.util.UUID

/**
 * 单个倒计时卡片的状态数据类
 * 这是一个纯数据类，所有可变状态由 ViewModel 管理
 */
data class TimerState(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "倒计时",
    val remainingTimeMs: Long = 0L,
    val initialTargetTimeMs: Long = 0L,
    val isRunning: Boolean = false,
    val ringtoneUri: Uri? = null,
    val isRingtoneEnabled: Boolean = true
) {
    companion object {
        /**
         * 创建默认的倒计时状态
         */
        fun createDefault(): TimerState {
            return TimerState(
                id = UUID.randomUUID().toString(),
                name = "倒计时 ${System.currentTimeMillis() % 1000}",
                remainingTimeMs = 60000L, // 默认1分钟
                initialTargetTimeMs = 60000L,
                isRunning = false,
                ringtoneUri = null,
                isRingtoneEnabled = true
            )
        }
    }
}